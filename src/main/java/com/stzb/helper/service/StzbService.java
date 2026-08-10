package com.stzb.helper.service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.stzb.helper.global.GlobalVariables;
import com.stzb.helper.global.LogWriter;
import com.stzb.helper.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Type;
import java.util.*;

@Service
public class StzbService {

    private static final LogWriter logger = LogWriter.getInstance();
    private static final Gson gson = new Gson();

    @Autowired
    private TeamUserService teamUserService;

    @Autowired
    private TeamUserRepository teamUserRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private BattleReportRepository battleReportRepository;

    @Autowired
    private BattleReportCustomRepository battleReportCustomRepository;

    @Autowired
    private BookDataRepository bookDataRepository;

    public List<TeamUser> getTeamUser(String group) {
        if (group != null && !group.isEmpty()) {
            return teamUserRepository.findByGroup(group);
        }
        return teamUserRepository.findAll();
    }

    public List<String> getTeamGroup() {
        return teamUserRepository.findDistinctGroups();
    }

    @Transactional
    public Task createTask(String name, int tasktime, List<String> target, List<String> taskpos) {
        Task task = new Task();
        task.setName(name);
        task.setTime(tasktime);
        task.setPos(Task.toTaskPos(taskpos.toArray(new String[0])));
        task.setTarget(gson.toJson(target));
        task.setStatus(0);

        List<TeamUser> teamUsers = teamUserRepository.findAll();
        List<TeamUser> targetUsers = new ArrayList<>();
        for (TeamUser user : teamUsers) {
            if (target.contains(user.getGroup())) {
                targetUsers.add(user);
            }
        }
        task.setTargetUserNum(targetUsers.size());
        task.setCompleteUserNum(0);

        Map<Integer, TaskUserList> userList = new HashMap<>();
        for (TeamUser user : targetUsers) {
            userList.put(user.getId(), new TaskUserList(user.getId(), user.getName(), user.getGroup()));
        }
        task.setUserList(gson.toJson(userList));

        return taskRepository.save(task);
    }

    public List<Task> getTaskList() {
        return taskRepository.findAllByOrderByIdDesc();
    }

    public Map<String, Object> getGroupWu() {
        List<TeamUser> allUsers = teamUserRepository.findAll();
        Map<String, GroupWuStats> statsMap = new HashMap<>();

        for (TeamUser user : allUsers) {
            String group = user.getGroup();
            GroupWuStats stats = statsMap.computeIfAbsent(group, k -> new GroupWuStats());
            stats.memberCount++;
            stats.totalWu += user.getWu();
            if (user.getWu() == 0) {
                stats.zeroWuCount++;
            }
        }

        List<Map<String, Object>> results = new ArrayList<>();
        for (Map.Entry<String, GroupWuStats> entry : statsMap.entrySet()) {
            GroupWuStats stats = entry.getValue();
            Map<String, Object> result = new HashMap<>();
            result.put("group", entry.getKey());
            result.put("member_count", stats.memberCount);
            result.put("total_wu", stats.totalWu);
            result.put("average_wu", stats.memberCount > 0 ? stats.totalWu / stats.memberCount : 0);
            result.put("zero_wu_count", stats.zeroWuCount);
            results.add(result);
        }

        results.sort((a, b) -> Integer.compare((Integer) b.get("total_wu"), (Integer) a.get("total_wu")));

        Map<String, Object> response = new HashMap<>();
        response.put("data", results);
        return response;
    }

    private static class GroupWuStats {
        int memberCount = 0;
        int totalWu = 0;
        int zeroWuCount = 0;
    }

    @Transactional
    public void deleteTask(int id) {
        taskRepository.deleteById(id);
    }

    public void enableGetReport(int pos) {
        GlobalVariables.WebExVar.neededReportPos = pos;
        GlobalVariables.WebExVar.needGetReport = true;
        logger.write(pos == 0
                ? "已开启考勤战报抓取：全部坐标"
                : "已开启考勤战报抓取：仅 wid=" + pos);
    }

    public void disableGetReport() {
        GlobalVariables.WebExVar.needGetReport = false;
        logger.write("已停止考勤战报抓取");
    }

    public long getReportNumByTaskId(int id) {
        Optional<Task> taskOpt = taskRepository.findById(id);
        if (taskOpt.isEmpty()) {
            return 0;
        }
        return reportRepository.countByWid(taskOpt.get().getPos());
    }

    @Transactional
    public void statisticsReport(int id) {
        Optional<Task> taskOpt = taskRepository.findById(id);
        if (taskOpt.isEmpty()) {
            return;
        }

        Task task = taskOpt.get();
        Map<Integer, TaskUserList> userList = parseUserList(task.getUserList());
        if (userList == null) {
            userList = new HashMap<>();
        }

        task.setCompleteUserNum(0);
        for (Map.Entry<Integer, TaskUserList> entry : userList.entrySet()) {
            TaskUserList user = entry.getValue();

            long atkNum = reportRepository.countByWidAndAttackNameAndGarrison(task.getPos(), user.getName(), 0);
            long disNum = reportRepository.countByWidAndAttackNameAndGarrison(task.getPos(), user.getName(), 1);
            long atkTeamNum = reportRepository.countDistinctAttackBaseHeroid(task.getPos(), user.getName(), 0);
            long disTeamNum = reportRepository.countDistinctAttackBaseHeroid(task.getPos(), user.getName(), 1);

            user.setAtkNum((int) atkNum);
            user.setDisNum((int) disNum);
            user.setAtkTeamNum((int) atkTeamNum);
            user.setDisTeamNum((int) disTeamNum);

            if (atkNum > 0 || disNum > 0) {
                task.setCompleteUserNum(task.getCompleteUserNum() + 1);
            }
        }

        task.setStatus(1);
        task.setUserList(gson.toJson(userList));
        taskRepository.save(task);
    }

    public Optional<Task> getTask(int id) {
        return taskRepository.findById(id);
    }

    @Transactional
    public void deleteTaskReport(int id) {
        Optional<Task> taskOpt = taskRepository.findById(id);
        if (taskOpt.isEmpty()) {
            return;
        }

        Task task = taskOpt.get();
        reportRepository.deleteByWid(task.getPos());

        task.setCompleteUserNum(0);
        task.setStatus(0);

        Map<Integer, TaskUserList> userList = parseUserList(task.getUserList());
        if (userList != null) {
            for (TaskUserList user : userList.values()) {
                user.setAtkNum(0);
                user.setDisNum(0);
                user.setAtkTeamNum(0);
                user.setDisTeamNum(0);
            }
            task.setUserList(gson.toJson(userList));
        }

        taskRepository.save(task);
    }

    public void enableGetBattleReport() {
        GlobalVariables.WebExVar.needGetBattleData = true;
        GlobalVariables.WebExVar.needGetReport = false;
        logger.write("已开启详细战报，考勤战报暂停");
    }

    public void disableGetBattleReport() {
        GlobalVariables.WebExVar.needGetBattleData = false;
        // 关闭详细战后恢复默认考勤抓取
        GlobalVariables.WebExVar.needGetReport = true;
        logger.write("已关闭详细战报，考勤战报恢复默认开启");
    }

    public void enableBookData() {
        GlobalVariables.WebExVar.needPushBookData = true;
    }

    public void disableBookData() {
        GlobalVariables.WebExVar.needPushBookData = false;
    }

    private Map<Integer, TaskUserList> parseUserList(String userListJson) {
        if (userListJson == null || userListJson.isEmpty()) {
            return null;
        }
        Type type = new TypeToken<Map<Integer, TaskUserList>>() {}.getType();
        return gson.fromJson(userListJson, type);
    }

    public Map<String, Object> getPlayerTeam(String name, String uname, String idu, int page, int pageSize) {
        return battleReportCustomRepository.getPlayerTeam(name, uname, idu, page, pageSize);
    }

    public Map<String, Object> getTeamWinRate(String name, String uname, String idu, int page, int pageSize, int minLevel, int minHp) {
        return battleReportCustomRepository.getTeamWinRate(name, uname, idu, page, pageSize, minLevel, minHp);
    }

    public List<BookData> getBookDataList() {
        return bookDataRepository.findAllByOrderByCapturedAtDesc();
    }

    public Map<String, Object> getGroupStats(String group) {
        return teamUserService.getGroupStats(group);
    }
}