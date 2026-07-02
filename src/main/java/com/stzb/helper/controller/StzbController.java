package com.stzb.helper.controller;

import com.stzb.helper.global.GlobalVariables;
import com.stzb.helper.global.LogWriter;
import com.stzb.helper.global.Response;
import com.stzb.helper.model.*;
import com.stzb.helper.service.StzbService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class StzbController {

    @Autowired
    private StzbService stzbService;

    @GetMapping("/teamUser")
    public ResponseEntity<Response> getTeamUser(@RequestParam(required = false) String group) {
        try {
            List<TeamUser> users = stzbService.getTeamUser(group);
            return ResponseEntity.ok(Response.success(users));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @GetMapping("/teamGroup")
    public ResponseEntity<Response> getTeamGroup() {
        try {
            List<String> groups = stzbService.getTeamGroup();
            return ResponseEntity.ok(Response.success(groups));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @PostMapping("/task")
    public ResponseEntity<Response> createTask(@RequestBody Map<String, Object> params) {
        try {
            String name = (String) params.get("name");
            int tasktime = ((Number) params.get("time")).intValue();
            List<String> target = (List<String>) params.get("target");
            List<String> taskpos = (List<String>) params.get("pos");

            Task task = stzbService.createTask(name, tasktime, target, taskpos);
            return ResponseEntity.ok(Response.success(task, "创建任务成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error("创建任务失败: " + e.getMessage()));
        }
    }

    @GetMapping("/task")
    public ResponseEntity<Response> getTaskList() {
        try {
            List<Task> tasks = stzbService.getTaskList();
            return ResponseEntity.ok(Response.success(tasks));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @GetMapping("/groupWu")
    public ResponseEntity<Response> getGroupWu() {
        try {
            Map<String, Object> stats = stzbService.getGroupWu();
            return ResponseEntity.ok(Response.success(stats.get("data")));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @DeleteMapping("/task/{id}")
    public ResponseEntity<Response> deleteTask(@PathVariable int id) {
        try {
            stzbService.deleteTask(id);
            return ResponseEntity.ok(Response.success(null, "删除任务成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error("删除任务失败: " + e.getMessage()));
        }
    }

    @PostMapping("/report/enable")
    public ResponseEntity<Response> enableGetReport(@RequestBody Map<String, Integer> params) {
        try {
            int pos = params.get("pos");
            stzbService.enableGetReport(pos);
            return ResponseEntity.ok(Response.success(null, "开启获取战报成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @PostMapping("/report/disable")
    public ResponseEntity<Response> disableGetReport() {
        try {
            stzbService.disableGetReport();
            return ResponseEntity.ok(Response.success(null, "停止获取战报"));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @GetMapping("/report/count")
    public ResponseEntity<Response> getReportNumByTaskId(@RequestParam int id) {
        try {
            long count = stzbService.getReportNumByTaskId(id);
            Map<String, Long> result = new HashMap<>();
            result.put("count", count);
            return ResponseEntity.ok(Response.success(result));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @PostMapping("/report/statistics")
    public ResponseEntity<Response> statisticsReport(@RequestBody Map<String, Integer> params) {
        try {
            int id = params.get("id");
            stzbService.statisticsReport(id);
            return ResponseEntity.ok(Response.success(null, "统计完成"));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @GetMapping("/task/{id}")
    public ResponseEntity<Response> getTask(@PathVariable int id) {
        try {
            var task = stzbService.getTask(id);
            if (task.isEmpty()) {
                return ResponseEntity.ok(Response.error("任务不存在"));
            }
            return ResponseEntity.ok(Response.success(task.get()));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @PostMapping("/task/report/delete")
    public ResponseEntity<Response> deleteTaskReport(@RequestBody Map<String, Integer> params) {
        try {
            int id = params.get("id");
            stzbService.deleteTaskReport(id);
            return ResponseEntity.ok(Response.success(null, "清理战报成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @PostMapping("/battleReport/enable")
    public ResponseEntity<Response> enableGetBattleReport() {
        try {
            stzbService.enableGetBattleReport();
            return ResponseEntity.ok(Response.success(null, "开启获取详细战报成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @PostMapping("/battleReport/disable")
    public ResponseEntity<Response> disableGetBattleReport() {
        try {
            stzbService.disableGetBattleReport();
            return ResponseEntity.ok(Response.success(null, "关闭获取详细战报成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @PostMapping("/bookData/enable")
    public ResponseEntity<Response> enableBookData() {
        try {
            stzbService.enableBookData();
            return ResponseEntity.ok(Response.success(null, "开启主公簿数据推送成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @PostMapping("/bookData/disable")
    public ResponseEntity<Response> disableBookData() {
        try {
            stzbService.disableBookData();
            return ResponseEntity.ok(Response.success(null, "关闭主公簿数据推送成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @GetMapping("/dbList")
    public ResponseEntity<Response> getDbList() {
        try {
            return ResponseEntity.ok(Response.success(java.util.Collections.emptyList(), "MySQL 模式下不支持数据库切换"));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error("获取数据库列表失败: " + e.getMessage()));
        }
    }

    @GetMapping("/logs")
    public ResponseEntity<Response> getLogs() {
        try {
            List<String> logs = LogWriter.getInstance().getLogs();
            return ResponseEntity.ok(Response.success(logs));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @GetMapping("/version")
    public ResponseEntity<Response> getVersion() {
        try {
            return ResponseEntity.ok(Response.success(GlobalVariables.VERSION));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @GetMapping("/playerTeam")
    public ResponseEntity<Response> getPlayerTeam(
            @RequestParam(defaultValue = "") String name,
            @RequestParam(defaultValue = "") String uname,
            @RequestParam(defaultValue = "") String idu,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "50") int pageSize) {
        try {
            Map<String, Object> result = stzbService.getPlayerTeam(name, uname, idu, page, pageSize);
            return ResponseEntity.ok(Response.success(result));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error("查询失败: " + e.getMessage()));
        }
    }

    @GetMapping("/bookData")
    public ResponseEntity<Response> getBookData() {
        try {
            return ResponseEntity.ok(Response.success(stzbService.getBookDataList()));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error("查询主公簿数据失败: " + e.getMessage()));
        }
    }

    @GetMapping("/teamWinRate")
    public ResponseEntity<Response> getTeamWinRate(
            @RequestParam(defaultValue = "") String name,
            @RequestParam(defaultValue = "") String uname,
            @RequestParam(defaultValue = "") String idu,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "50") int pageSize,
            @RequestParam(defaultValue = "15") int minLevel,
            @RequestParam(defaultValue = "10000") int minHp) {
        try {
            Map<String, Object> result = stzbService.getTeamWinRate(name, uname, idu, page, pageSize, minLevel, minHp);
            return ResponseEntity.ok(Response.success(result));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error("查询失败: " + e.getMessage()));
        }
    }
}