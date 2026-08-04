package com.stzb.helper.service;

import com.stzb.helper.global.LogWriter;
import com.stzb.helper.model.*;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 官网武将/战法/宝物图鉴查询（读 stzb_heroes / stzb_skills / stzb_gears）。
 */
@Service
public class StzbCatalogService {

    private static final LogWriter logger = LogWriter.getInstance();

    @Autowired
    private StzbHeroRepository heroRepository;

    @Autowired
    private StzbSkillRepository skillRepository;

    @Autowired
    private StzbGearRepository gearRepository;

    @PostConstruct
    public void logCounts() {
        long heroes = heroRepository.count();
        long skills = skillRepository.count();
        long gears = gearRepository.count();
        logger.write("[图鉴] 已连接官网库 武将=" + heroes + " 战法=" + skills + " 宝物=" + gears);
        if (heroes == 0) {
            logger.write("[图鉴] 警告: stzb_heroes 为空，请先导入 sql/initWJBWZF/stzb_heroes_full.sql");
        }
    }

    public Optional<StzbHero> findHero(long id) {
        if (id <= 0 || id > Integer.MAX_VALUE) {
            return Optional.empty();
        }
        return heroRepository.findById((int) id);
    }

    public Optional<StzbSkill> findSkill(long id) {
        if (id <= 0 || id > Integer.MAX_VALUE) {
            return Optional.empty();
        }
        return skillRepository.findById((int) id);
    }

    public Optional<StzbGear> findGear(long id) {
        if (id <= 0 || id > Integer.MAX_VALUE) {
            return Optional.empty();
        }
        return gearRepository.findById((int) id);
    }

    public String resolveHeroName(long id) {
        return findHero(id).map(StzbHero::getName).orElse(null);
    }

    public String resolveSkillName(long id) {
        return findSkill(id).map(StzbSkill::getName).orElse(null);
    }

    public String resolveGearName(long id) {
        return findGear(id).map(StzbGear::getName).orElse(null);
    }

    /** 武将详情 + 主战法（从 skills 表补全） */
    public Map<String, Object> getHeroDetail(long heroId) {
        Optional<StzbHero> opt = findHero(heroId);
        if (opt.isEmpty()) {
            return null;
        }
        StzbHero h = opt.get();
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", h.getId());
        map.put("name", h.getName());
        map.put("unique_name", h.getUniqueName());
        map.put("country", h.getCountry());
        map.put("type", h.getType());
        map.put("type_availible", h.getTypeAvailible());
        map.put("quality", h.getQuality());
        map.put("cost", h.getCost());
        map.put("distance", h.getDistance());
        map.put("sex", h.getSex());
        map.put("attack", h.getAttack());
        map.put("def", h.getDef());
        map.put("speed", h.getSpeed());
        map.put("ruse", h.getRuse());
        map.put("siege", h.getSiege());
        map.put("att_grow", h.getAttGrow());
        map.put("def_grow", h.getDefGrow());
        map.put("speed_grow", h.getSpeedGrow());
        map.put("ruse_grow", h.getRuseGrow());
        map.put("siege_grow", h.getSiegeGrow());
        map.put("group_name", h.getGroupName());
        map.put("policy_name", h.getPolicyName());
        map.put("policy_desc", h.getPolicyDesc());

        Map<String, Object> mainSkill = skillBrief(h.getMethodId(), h.getMethodName(), h.getMethodDesc());
        map.put("main_skill", mainSkill);
        if (h.getMethodId() != null) {
            findSkill(h.getMethodId()).ifPresent(s -> map.put("main_skill_detail", skillToMap(s)));
        }
        map.put("source", "stzb_heroes");
        return map;
    }

    private Map<String, Object> skillBrief(Integer id, String name, String desc) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id);
        m.put("name", name);
        m.put("desc", desc);
        return m;
    }

    public Map<String, Object> skillToMap(StzbSkill s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", s.getId());
        m.put("name", s.getName());
        m.put("type", s.getType());
        m.put("soldier_type", s.getSoldierType());
        m.put("target_type", s.getTargetType());
        m.put("zf_quality", s.getZfQuality());
        m.put("probability", s.getProbability());
        m.put("distance", s.getDistance());
        m.put("effect", s.getEffect());
        m.put("desc", s.getDesc());
        m.put("desc_level1", s.getDescLevel1());
        m.put("dismantling", s.getDismantling());
        return m;
    }

    public Map<String, Object> gearToMap(StzbGear g) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", g.getId());
        m.put("name", g.getName());
        m.put("type", g.getType());
        m.put("quality", g.getQuality());
        m.put("skill_name", g.getSkillName());
        m.put("skill_desc", g.getSkillDesc());
        m.put("obtain", g.getObtain());
        m.put("condition", g.getCondition());
        m.put("desc", g.getDesc());
        return m;
    }

    public Map<String, Object> lookupHeroIds(List<Long> ids) {
        Map<String, Object> result = new LinkedHashMap<>();
        List<Map<String, Object>> list = new ArrayList<>();
        for (Long id : ids) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("hero_id", id);
            findHero(id).ifPresentOrElse(h -> {
                item.put("hero_name", h.getName());
                item.put("unique_name", h.getUniqueName());
                item.put("country", h.getCountry());
                item.put("type", h.getType());
                item.put("method_id", h.getMethodId());
                item.put("method_name", h.getMethodName());
                item.put("known", true);
                item.put("source", "stzb_heroes");
            }, () -> {
                item.put("hero_name", null);
                item.put("known", false);
                item.put("note", "stzb_heroes 无此卡牌ID(可能是runtime ID)");
            });
            list.add(item);
        }
        result.put("heroes", list);
        result.put("total", list.size());
        result.put("known_count", list.stream().filter(m -> Boolean.TRUE.equals(m.get("known"))).count());
        return result;
    }

    public List<StzbHero> searchHeroes(String name, String country) {
        if (name != null && !name.isBlank()) {
            return heroRepository.findByNameContaining(name.trim());
        }
        if (country != null && !country.isBlank()) {
            return heroRepository.findByCountry(country.trim());
        }
        return List.of();
    }

    public List<StzbSkill> searchSkills(String name) {
        if (name == null || name.isBlank()) {
            return List.of();
        }
        return skillRepository.findByNameContaining(name.trim());
    }

    public List<StzbGear> searchGears(String name) {
        if (name == null || name.isBlank()) {
            return List.of();
        }
        return gearRepository.findByNameContaining(name.trim());
    }

    public Map<String, Object> catalogStats() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("heroes", heroRepository.count());
        m.put("skills", skillRepository.count());
        m.put("gears", gearRepository.count());
        return m;
    }
}
