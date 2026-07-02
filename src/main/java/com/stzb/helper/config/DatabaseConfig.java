package com.stzb.helper.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

@Component
public class DatabaseConfig {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseConfig.class);
    private boolean initialized = false;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @EventListener(ContextRefreshedEvent.class)
    public void onContextRefreshed() {
        if (!initialized) {
            initialized = true;
            logger.info("数据库初始化完成");
            createIndexes();
        }
    }

    private void createIndexes() {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            em.getTransaction().begin();
            String[] indexes = {
                    "ALTER TABLE battle_report ADD INDEX IF NOT EXISTS idx_br_attack_name(attack_name)",
                    "ALTER TABLE battle_report ADD INDEX IF NOT EXISTS idx_br_defend_name(defend_name)",
                    "ALTER TABLE battle_report ADD INDEX IF NOT EXISTS idx_br_attack_union_name(attack_union_name)",
                    "ALTER TABLE battle_report ADD INDEX IF NOT EXISTS idx_br_defend_union_name(defend_union_name)",
                    "ALTER TABLE battle_report ADD INDEX IF NOT EXISTS idx_br_npc(npc)",
                    "ALTER TABLE battle_report ADD INDEX IF NOT EXISTS idx_br_attack_hero1_id(attack_hero1_id)",
                    "ALTER TABLE battle_report ADD INDEX IF NOT EXISTS idx_br_defend_hero1_id(defend_hero1_id)",
                    "ALTER TABLE report ADD INDEX IF NOT EXISTS idx_report_wid(wid)",
                    "ALTER TABLE report ADD INDEX IF NOT EXISTS idx_report_attack_name(attack_name)",
                    "ALTER TABLE team_user ADD INDEX IF NOT EXISTS idx_team_user_group(`group`)",
                    "ALTER TABLE team_user ADD INDEX IF NOT EXISTS idx_team_user_name(name)"
            };
            for (String sql : indexes) {
                try {
                    em.createNativeQuery(sql).executeUpdate();
                } catch (Exception e) {
                    logger.warn("创建索引失败: {}", e.getMessage());
                }
            }
            em.getTransaction().commit();
            logger.info("索引创建完成");
        } catch (Exception e) {
            logger.error("创建索引出错: {}", e.getMessage());
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
        } finally {
            em.close();
        }
    }
}