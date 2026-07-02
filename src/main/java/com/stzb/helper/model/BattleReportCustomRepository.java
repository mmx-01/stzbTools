package com.stzb.helper.model;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class BattleReportCustomRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public Map<String, Object> getPlayerTeam(String name, String uname, String idu, int page, int pageSize) {
        if (page < 1) page = 1;
        if (pageSize < 1 || pageSize > 200) pageSize = 50;

        String namePattern = "%" + name + "%";
        String unamePattern = "%" + uname + "%";
        String iduPattern = "%" + idu + "%";

        String baseQuery = "WITH ranked_data AS (" +
                "SELECT attack_name AS player_name, attack_hero1_id AS hero1_id, attack_hero2_id AS hero2_id, attack_hero3_id AS hero3_id, " +
                "attack_hero1_level AS hero1_level, attack_hero2_level AS hero2_level, attack_hero3_level AS hero3_level, " +
                "attack_hero1_star AS hero1_star, attack_hero2_star AS hero2_star, attack_hero3_star AS hero3_star, " +
                "attack_total_star AS total_star, attack_hp AS hp, attacker_gear_info AS gear, attack_hero_type AS hero_type, " +
                "attack_idu AS idu, time, all_skill_info, battle_id, 'attack' AS role, " +
                "ROW_NUMBER() OVER (PARTITION BY attack_name, attack_hero1_id ORDER BY attack_hero1_level DESC, time DESC) AS rn " +
                "FROM battle_report " +
                "WHERE attack_hero1_id != 0 AND attack_hero2_id != 0 AND attack_hero3_id != 0 " +
                "AND attack_hero1_level >= 15 AND attack_hero2_level >= 15 AND attack_hero3_level >= 15 " +
                "AND attack_hp >= 10000 " +
                "AND attack_name LIKE ?1 AND attack_union_name LIKE ?2 AND attack_idu LIKE ?3 " +
                "AND npc = 0 AND all_skill_info != '' AND all_skill_info IS NOT NULL " +
                "UNION ALL " +
                "SELECT defend_name AS player_name, defend_hero1_id AS hero1_id, defend_hero2_id AS hero2_id, defend_hero3_id AS hero3_id, " +
                "defend_hero1_level AS hero1_level, defend_hero2_level AS hero2_level, defend_hero3_level AS hero3_level, " +
                "defend_hero1_star AS hero1_star, defend_hero2_star AS hero2_star, defend_hero3_star AS hero3_star, " +
                "defend_total_star AS total_star, defend_hp AS hp, defender_gear_info AS gear, defend_hero_type AS hero_type, " +
                "defend_idu AS idu, time, all_skill_info, battle_id, 'defend' AS role, " +
                "ROW_NUMBER() OVER (PARTITION BY defend_name, defend_hero1_id ORDER BY defend_hero1_level DESC, time DESC) AS rn " +
                "FROM battle_report " +
                "WHERE defend_hero1_id != 0 AND defend_hero2_id != 0 AND defend_hero3_id != 0 " +
                "AND defend_hero1_level >= 15 AND defend_hero2_level >= 15 AND defend_hero3_level >= 15 " +
                "AND defend_hp >= 10000 " +
                "AND defend_name LIKE ?4 AND defend_union_name LIKE ?5 AND defend_idu LIKE ?6 " +
                "AND npc = 0 AND all_skill_info != '' AND all_skill_info IS NOT NULL " +
                "), deduplicated_data AS (" +
                "SELECT *, ROW_NUMBER() OVER (PARTITION BY player_name, hero1_id, hero2_id, hero3_id ORDER BY time DESC) AS dedup_rn " +
                "FROM ranked_data WHERE rn = 1" +
                ")";

        String countQuery = baseQuery + " SELECT COUNT(*) FROM deduplicated_data WHERE dedup_rn = 1";
        Query countQ = entityManager.createNativeQuery(countQuery);
        countQ.setParameter(1, namePattern);
        countQ.setParameter(2, unamePattern);
        countQ.setParameter(3, iduPattern);
        countQ.setParameter(4, namePattern);
        countQ.setParameter(5, unamePattern);
        countQ.setParameter(6, iduPattern);
        long total = ((Number) countQ.getSingleResult()).longValue();

        int offset = (page - 1) * pageSize;
        String dataQuery = baseQuery + " SELECT player_name, hero1_id, hero2_id, hero3_id, hero1_level, hero2_level, hero3_level, " +
                "hero1_star, hero2_star, hero3_star, total_star, hp, gear, hero_type, idu, time, all_skill_info, battle_id, role " +
                "FROM deduplicated_data WHERE dedup_rn = 1 ORDER BY player_name, time DESC LIMIT ?7 OFFSET ?8";
        Query dataQ = entityManager.createNativeQuery(dataQuery);
        dataQ.setParameter(1, namePattern);
        dataQ.setParameter(2, unamePattern);
        dataQ.setParameter(3, iduPattern);
        dataQ.setParameter(4, namePattern);
        dataQ.setParameter(5, unamePattern);
        dataQ.setParameter(6, iduPattern);
        dataQ.setParameter(7, pageSize);
        dataQ.setParameter(8, offset);

        List<Object[]> results = dataQ.getResultList();
        List<Map<String, Object>> list = new ArrayList<>();
        for (Object[] row : results) {
            Map<String, Object> item = new HashMap<>();
            item.put("player_name", row[0]);
            item.put("hero1_id", row[1]);
            item.put("hero2_id", row[2]);
            item.put("hero3_id", row[3]);
            item.put("hero1_level", row[4]);
            item.put("hero2_level", row[5]);
            item.put("hero3_level", row[6]);
            item.put("hero1_star", row[7]);
            item.put("hero2_star", row[8]);
            item.put("hero3_star", row[9]);
            item.put("total_star", row[10]);
            item.put("hp", row[11]);
            item.put("gear", row[12]);
            item.put("hero_type", row[13]);
            item.put("idu", row[14]);
            item.put("time", row[15]);
            item.put("all_skill_info", row[16]);
            item.put("battle_id", row[17]);
            item.put("role", row[18]);
            list.add(item);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("list", list);
        response.put("total", total);
        response.put("page", page);
        response.put("pageSize", pageSize);
        return response;
    }

    public Map<String, Object> getTeamWinRate(String name, String uname, String idu, int page, int pageSize, int minLevel, int minHp) {
        if (page < 1) page = 1;
        if (pageSize < 1 || pageSize > 200) pageSize = 50;

        String namePattern = "%" + name + "%";
        String unamePattern = "%" + uname + "%";
        String iduPattern = "%" + idu + "%";

        String baseQuery = "WITH battle_stats AS (" +
                "SELECT attack_name AS player_name, attack_hero1_id AS hero1_id, attack_hero2_id AS hero2_id, attack_hero3_id AS hero3_id, " +
                "attack_hero1_level AS hero1_level, attack_hero2_level AS hero2_level, attack_hero3_level AS hero3_level, " +
                "attack_hero1_star AS hero1_star, attack_hero2_star AS hero2_star, attack_hero3_star AS hero3_star, " +
                "attack_total_star AS total_star, attack_idu AS idu, time, all_skill_info, 'attack' AS role, " +
                "CASE WHEN result = 0 THEN 1 ELSE 0 END AS loss, " +
                "CASE WHEN result IN (6,7,8,13) THEN 1 ELSE 0 END AS draw, " +
                "CASE WHEN result IN (1,2,3,4,10,18,19) THEN 1 ELSE 0 END AS win " +
                "FROM battle_report " +
                "WHERE attack_hero1_id != 0 AND attack_hero2_id != 0 AND attack_hero3_id != 0 " +
                "AND attack_hero1_level >= ?1 AND attack_hero2_level >= ?1 AND attack_hero3_level >= ?1 " +
                "AND attack_hp >= ?2 " +
                "AND defend_hero1_level >= ?1 AND defend_hero2_level >= ?1 AND defend_hero3_level >= ?1 " +
                "AND defend_hp >= ?2 " +
                "AND LENGTH(all_skill_info) - LENGTH(REPLACE(all_skill_info, ';', '')) = 6 " +
                "AND LENGTH(REPLACE(all_skill_info, ',0,', ',')) = LENGTH(all_skill_info) " +
                "AND attack_name LIKE ?3 AND attack_union_name LIKE ?4 AND attack_idu LIKE ?5 " +
                "AND npc = 0 AND result IN (0,1,2,3,4,6,7,8,10,13,18,19) " +
                "UNION ALL " +
                "SELECT defend_name AS player_name, defend_hero1_id AS hero1_id, defend_hero2_id AS hero2_id, defend_hero3_id AS hero3_id, " +
                "defend_hero1_level AS hero1_level, defend_hero2_level AS hero2_level, defend_hero3_level AS hero3_level, " +
                "defend_hero1_star AS hero1_star, defend_hero2_star AS hero2_star, defend_hero3_star AS hero3_star, " +
                "defend_total_star AS total_star, defend_idu AS idu, time, all_skill_info, 'defend' AS role, " +
                "CASE WHEN result IN (1,2,3,4,10,18,19) THEN 1 ELSE 0 END AS loss, " +
                "CASE WHEN result IN (6,7,8,13) THEN 1 ELSE 0 END AS draw, " +
                "CASE WHEN result = 0 THEN 1 ELSE 0 END AS win " +
                "FROM battle_report " +
                "WHERE defend_hero1_id != 0 AND defend_hero2_id != 0 AND defend_hero3_id != 0 " +
                "AND defend_hero1_level >= ?6 AND defend_hero2_level >= ?6 AND defend_hero3_level >= ?6 " +
                "AND defend_hp >= ?7 " +
                "AND attack_hero1_level >= ?6 AND attack_hero2_level >= ?6 AND attack_hero3_level >= ?6 " +
                "AND attack_hp >= ?7 " +
                "AND LENGTH(all_skill_info) - LENGTH(REPLACE(all_skill_info, ';', '')) = 6 " +
                "AND LENGTH(REPLACE(all_skill_info, ',0,', ',')) = LENGTH(all_skill_info) " +
                "AND defend_name LIKE ?8 AND defend_union_name LIKE ?9 AND defend_idu LIKE ?10 " +
                "AND npc = 0 AND result IN (0,1,2,3,4,6,7,8,10,13,18,19) " +
                "), aggregated AS (" +
                "SELECT player_name, hero1_id, hero2_id, hero3_id, " +
                "MAX(hero1_level) AS hero1_level, MAX(hero2_level) AS hero2_level, MAX(hero3_level) AS hero3_level, " +
                "MAX(hero1_star) AS hero1_star, MAX(hero2_star) AS hero2_star, MAX(hero3_star) AS hero3_star, " +
                "MAX(total_star) AS total_star, MAX(time) AS last_time, " +
                "SUM(win) AS win_count, SUM(loss) AS loss_count, SUM(draw) AS draw_count, COUNT(*) AS total_battles " +
                "FROM battle_stats GROUP BY player_name, hero1_id, hero2_id, hero3_id" +
                ")";

        String countQuery = baseQuery + " SELECT COUNT(*) FROM aggregated";
        Query countQ = entityManager.createNativeQuery(countQuery);
        countQ.setParameter(1, minLevel);
        countQ.setParameter(2, minHp);
        countQ.setParameter(3, namePattern);
        countQ.setParameter(4, unamePattern);
        countQ.setParameter(5, iduPattern);
        countQ.setParameter(6, minLevel);
        countQ.setParameter(7, minHp);
        countQ.setParameter(8, namePattern);
        countQ.setParameter(9, unamePattern);
        countQ.setParameter(10, iduPattern);
        long total = ((Number) countQ.getSingleResult()).longValue();

        int offset = (page - 1) * pageSize;
        String dataQuery = baseQuery + " SELECT player_name, hero1_id, hero2_id, hero3_id, hero1_level, hero2_level, hero3_level, " +
                "hero1_star, hero2_star, hero3_star, total_star, last_time, win_count, loss_count, draw_count, total_battles, " +
                "ROUND(CAST(win_count AS REAL) / total_battles * 100, 1) AS win_rate " +
                "FROM aggregated ORDER BY total_battles DESC, win_rate DESC LIMIT ?11 OFFSET ?12";
        Query dataQ = entityManager.createNativeQuery(dataQuery);
        dataQ.setParameter(1, minLevel);
        dataQ.setParameter(2, minHp);
        dataQ.setParameter(3, namePattern);
        dataQ.setParameter(4, unamePattern);
        dataQ.setParameter(5, iduPattern);
        dataQ.setParameter(6, minLevel);
        dataQ.setParameter(7, minHp);
        dataQ.setParameter(8, namePattern);
        dataQ.setParameter(9, unamePattern);
        dataQ.setParameter(10, iduPattern);
        dataQ.setParameter(11, pageSize);
        dataQ.setParameter(12, offset);

        List<Object[]> results = dataQ.getResultList();
        List<Map<String, Object>> list = new ArrayList<>();
        for (Object[] row : results) {
            Map<String, Object> item = new HashMap<>();
            item.put("player_name", row[0]);
            item.put("hero1_id", row[1]);
            item.put("hero2_id", row[2]);
            item.put("hero3_id", row[3]);
            item.put("hero1_level", row[4]);
            item.put("hero2_level", row[5]);
            item.put("hero3_level", row[6]);
            item.put("hero1_star", row[7]);
            item.put("hero2_star", row[8]);
            item.put("hero3_star", row[9]);
            item.put("total_star", row[10]);
            item.put("last_time", row[11]);
            item.put("win_count", row[12]);
            item.put("loss_count", row[13]);
            item.put("draw_count", row[14]);
            item.put("total_battles", row[15]);
            item.put("win_rate", row[16]);
            list.add(item);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("list", list);
        response.put("total", total);
        response.put("page", page);
        response.put("pageSize", pageSize);
        return response;
    }
}