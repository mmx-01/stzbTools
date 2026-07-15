package com.stzb.helper.service;

import com.stzb.helper.global.LogWriter;
import com.stzb.helper.model.TeamUser;
import com.stzb.helper.model.TeamUserRepository;
import com.stzb.helper.model.TeamUserWuBaseline;
import com.stzb.helper.model.TeamUserWuBaselineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@Service
public class TeamUserService {

    private static final LogWriter logger = LogWriter.getInstance();
    private static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");

    private final Object syncLock = new Object();
    private volatile long lastSyncAt = 0;
    private volatile int lastSyncCount = 0;

    @Autowired
    private TeamUserRepository teamUserRepository;

    @Autowired
    private TeamUserWuBaselineRepository baselineRepository;

    @Transactional
    public void syncTeamUsers(List<TeamUser> teamUsers, List<Integer> ids) {
        synchronized (syncLock) {
            long now = System.currentTimeMillis();
            if (now - lastSyncAt < 2000 && lastSyncCount == teamUsers.size()) {
                return;
            }
            lastSyncAt = now;
            lastSyncCount = teamUsers.size();
        }

        String weekKey = currentWeekKey();
        long capturedAt = System.currentTimeMillis() / 1000;

        teamUserRepository.saveAll(teamUsers);
        updateWeekBaselines(teamUsers, weekKey, capturedAt);

        if (!ids.isEmpty()) {
            teamUserRepository.deleteByIdNotIn(ids);
        }

        logger.write("同盟成员已入库 " + teamUsers.size() + " 人，本周基准键=" + weekKey);
    }

    private void updateWeekBaselines(List<TeamUser> teamUsers, String weekKey, long capturedAt) {
        for (TeamUser user : teamUsers) {
            if (user.getId() == null) {
                continue;
            }
            int wu = user.getWu() != null ? user.getWu() : 0;
            Optional<TeamUserWuBaseline> existing = baselineRepository.findByUserIdAndWeekKey(user.getId(), weekKey);
            if (existing.isEmpty()) {
                baselineRepository.save(new TeamUserWuBaseline(user.getId(), weekKey, wu, capturedAt));
            }
        }
    }

    public Map<String, Object> getGroupStats(String groupFilter) {
        List<TeamUser> allUsers = teamUserRepository.findAll();
        if (allUsers.isEmpty()) {
            Map<String, Object> empty = new HashMap<>();
            empty.put("week_key", currentWeekKey());
            empty.put("member_total", 0);
            empty.put("groups", Collections.emptyList());
            return empty;
        }

        String weekKey = currentWeekKey();
        Map<Integer, Integer> weekWuMap = buildWeekWuMap(allUsers, weekKey);

        Map<String, List<TeamUser>> grouped = new LinkedHashMap<>();
        for (TeamUser user : allUsers) {
            String groupName = user.getGroup() != null ? user.getGroup() : "未分组";
            if (groupFilter != null && !groupFilter.isEmpty() && !groupFilter.equals(groupName)) {
                continue;
            }
            grouped.computeIfAbsent(groupName, k -> new ArrayList<>()).add(user);
        }

        List<Map<String, Object>> groups = new ArrayList<>();
        for (Map.Entry<String, List<TeamUser>> entry : grouped.entrySet()) {
            groups.add(buildGroupEntry(entry.getKey(), entry.getValue(), weekWuMap, groupFilter != null && !groupFilter.isEmpty()));
        }

        groups.sort((a, b) -> Integer.compare((Integer) b.get("average_wu"), (Integer) a.get("average_wu")));

        Map<String, Object> result = new HashMap<>();
        result.put("week_key", weekKey);
        result.put("member_total", allUsers.size());
        result.put("synced_at", lastSyncAt / 1000);
        result.put("groups", groups);
        return result;
    }

    private Map<String, Object> buildGroupEntry(String groupName, List<TeamUser> users,
                                                 Map<Integer, Integer> weekWuMap, boolean includeMembers) {
        int totalWu = 0;
        int totalWeekWu = 0;
        int zeroWuCount = 0;

        List<Map<String, Object>> members = new ArrayList<>();
        for (TeamUser user : users) {
            int wu = user.getWu() != null ? user.getWu() : 0;
            int weekWu = weekWuMap.getOrDefault(user.getId(), 0);
            totalWu += wu;
            totalWeekWu += weekWu;
            if (wu == 0) {
                zeroWuCount++;
            }

            if (includeMembers) {
                members.add(toMemberMap(user, weekWu));
            }
        }

        members.sort((a, b) -> Integer.compare((Integer) b.get("wu"), (Integer) a.get("wu")));

        int memberCount = users.size();
        Map<String, Object> group = new HashMap<>();
        group.put("group", groupName);
        group.put("member_count", memberCount);
        group.put("total_wu", totalWu);
        group.put("average_wu", memberCount > 0 ? totalWu / memberCount : 0);
        group.put("total_week_wu", totalWeekWu);
        group.put("average_week_wu", memberCount > 0 ? totalWeekWu / memberCount : 0);
        group.put("zero_wu_count", zeroWuCount);
        if (includeMembers) {
            group.put("members", members);
        }
        return group;
    }

    private Map<String, Object> toMemberMap(TeamUser user, int weekWu) {
        Map<String, Object> member = new LinkedHashMap<>();
        member.put("id", user.getId());
        member.put("name", user.getName());
        member.put("group", user.getGroup());
        member.put("wu", user.getWu());
        member.put("week_wu", weekWu);
        member.put("contribute_week", user.getContributeWeek());
        member.put("contribute_total", user.getContributeTotal());
        member.put("power", user.getPower());
        member.put("pos", user.getPos());
        member.put("join_time", user.getJoinTime());
        return member;
    }

    private Map<Integer, Integer> buildWeekWuMap(List<TeamUser> users, String weekKey) {
        Map<Integer, Integer> baselineMap = new HashMap<>();
        for (TeamUserWuBaseline baseline : baselineRepository.findByWeekKey(weekKey)) {
            baselineMap.put(baseline.getUserId(), baseline.getBaselineWu() != null ? baseline.getBaselineWu() : 0);
        }

        Map<Integer, Integer> weekWuMap = new HashMap<>();
        for (TeamUser user : users) {
            if (user.getId() == null) {
                continue;
            }
            int wu = user.getWu() != null ? user.getWu() : 0;
            int baseline = baselineMap.getOrDefault(user.getId(), wu);
            weekWuMap.put(user.getId(), Math.max(0, wu - baseline));
        }
        return weekWuMap;
    }

    static String currentWeekKey() {
        LocalDate monday = LocalDate.now(ZONE).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return monday.toString();
    }
}
