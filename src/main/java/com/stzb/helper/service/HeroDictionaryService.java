package com.stzb.helper.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.stzb.helper.global.LogWriter;
import com.stzb.helper.model.HeroReference;
import com.stzb.helper.model.HeroReferenceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 协议侧武将解析：名称一律查官网库 stzb_heroes，不再盲配对学习。
 * hero_reference 仅保留手动/主公簿补充（runtime ID 等）。
 */
@Service
public class HeroDictionaryService {

    private static final LogWriter logger = LogWriter.getInstance();
    private static final Pattern BRACKET_HERO = Pattern.compile("【[^·]*·([^·]+)·[^】]*】");
    private static final Pattern HERO_DEFAULT_NAME = Pattern.compile("^[\\u4e00-\\u9fa5]{2,6}$");
    private static final int H2100_IDX_LEVEL = 7;
    private static final int H2100_IDX_TYPE_ID_A = 9;
    private static final int H2100_IDX_TYPE_ID_B = 16;

    @Autowired
    private HeroReferenceRepository heroReferenceRepository;

    @Autowired
    private StzbCatalogService catalogService;

    /** 见过但官网库查不到的 ID（多为 runtime typeId） */
    private final Set<Long> unknownTypeIds = ConcurrentHashMap.newKeySet();

    @Transactional
    public HeroReference learn(long heroId, String heroName, String source, Integer sourceCmdId,
                               Integer level, Integer star, String rawHint) {
        if (heroId <= 0 || heroName == null || heroName.isBlank() || !looksLikeHeroDefaultName(heroName)) {
            return null;
        }
        // 官网库已有则不必再学
        if (catalogService.findHero(heroId).isPresent()) {
            unknownTypeIds.remove(heroId);
            return null;
        }

        Optional<HeroReference> existingOpt = heroReferenceRepository.findById(heroId);
        HeroReference ref = existingOpt.orElseGet(HeroReference::new);
        boolean isNew = ref.getHeroId() == null;
        boolean nameChanged = !heroName.equals(ref.getHeroName());

        ref.setHeroId(heroId);
        ref.setHeroName(heroName.trim());
        ref.setSource(source != null ? source : "manual");
        ref.setSourceCmdId(sourceCmdId);
        if (level != null) {
            ref.setLevel(level);
        }
        if (star != null) {
            ref.setStar(star);
        }
        if (rawHint != null && rawHint.length() > 500) {
            ref.setRawHint(rawHint.substring(0, 500));
        } else {
            ref.setRawHint(rawHint);
        }
        ref.setUpdatedAt(System.currentTimeMillis() / 1000);
        heroReferenceRepository.save(ref);
        unknownTypeIds.remove(heroId);

        if (isNew || nameChanged) {
            logger.write("[武将字典] 补充映射 heroId=" + heroId + " name=" + heroName
                    + " source=" + ref.getSource());
        }
        return ref;
    }

    @Transactional
    public void tryLearnFromProtocol(int cmdId, String json) {
        tryLearnFromProtocol(cmdId, json, true);
    }

    @Transactional
    public void tryLearnFromProtocol(int cmdId, String json, boolean verboseLog) {
        if (json == null || json.isBlank()) {
            return;
        }
        try {
            switch (cmdId) {
                case 90006, 5210 -> parseHeroSelectCmd(cmdId, json, verboseLog);
                case 2200 -> parse2200(json, verboseLog);
                case 2100 -> parse2100(json, verboseLog);
                case 6314 -> parse6314HeroGroups(json, verboseLog);
                default -> {
                }
            }
        } catch (Exception ignored) {
        }
    }

    @Transactional
    public void learnFromBookData(long heroId, String heroName) {
        // 官网库优先；仅当库中没有该 ID 时才写入学习表
        if (catalogService.findHero(heroId).isPresent()) {
            logger.write("[武将] 主公簿 heroId=" + heroId + " → " + catalogService.resolveHeroName(heroId)
                    + " (来自 stzb_heroes)");
            return;
        }
        learn(heroId, heroName, "book_data", 3686, null, null, null);
    }

    @Transactional
    public int purgeInvalidEntries() {
        List<HeroReference> all = heroReferenceRepository.findAll();
        int removed = 0;
        for (HeroReference ref : all) {
            // 官网库已覆盖的学习记录可删
            if (catalogService.findHero(ref.getHeroId()).isPresent()
                    || !looksLikeHeroDefaultName(ref.getHeroName())) {
                heroReferenceRepository.delete(ref);
                removed++;
            }
        }
        reconcileUnknownSet();
        logger.write("[武将字典] 清理 " + removed + " 条冗余/无效学习记录");
        return removed;
    }

    public void reimportBuiltinSeed() {
        // 已改用 stzb_heroes，seed 不再需要
        logger.write("[武将字典] 已改用 stzb_heroes 官网库，跳过 hero_seed 导入");
    }

    private void parseHeroSelectCmd(int cmdId, String json, boolean verboseLog) {
        JsonArray arr = JsonParser.parseString(json).getAsJsonArray();
        if (arr.isEmpty()) {
            return;
        }
        if (arr.size() >= 2 && arr.get(1).isJsonArray()) {
            parse5210Team(arr, verboseLog);
            return;
        }

        Long heroTypeId = asLong(arr.get(0));
        if (heroTypeId == null) {
            return;
        }
        String name = resolveName(heroTypeId);
        if (verboseLog) {
            if (catalogService.findHero(heroTypeId).isPresent()) {
                logger.write("[武将" + cmdId + "] 选中卡牌 id=" + heroTypeId + " → " + name);
            } else {
                trackUnknown(heroTypeId);
                logger.write("[武将" + cmdId + "] 选中 id=" + heroTypeId + " → " + name
                        + " (非官网卡牌ID，可能是 runtime)");
            }
        }
    }

    private void parse5210Team(JsonArray arr, boolean verboseLog) {
        Long leadId = asLong(arr.get(0));
        if (!arr.get(1).isJsonArray() || arr.get(1).getAsJsonArray().isEmpty()) {
            return;
        }
        JsonArray team = arr.get(1).getAsJsonArray().get(0).getAsJsonArray();
        List<Long> ids = new ArrayList<>();
        for (JsonElement el : team) {
            Long id = asLong(el);
            if (id != null && id > 0) {
                ids.add(id);
                if (catalogService.findHero(id).isEmpty()) {
                    trackUnknown(id);
                }
            }
        }
        if (verboseLog && !ids.isEmpty()) {
            List<String> resolved = new ArrayList<>();
            for (Long id : ids) {
                resolved.add(formatHero(id));
            }
            logger.write("[武将5210] 队伍 lead=" + leadId + " 三将=" + String.join(", ", resolved));
        }
    }

    private void parse2200(String json, boolean verboseLog) {
        JsonArray arr = JsonParser.parseString(json).getAsJsonArray();
        if (arr.isEmpty() || arr.get(0).getAsInt() != 2 || arr.size() < 3) {
            return;
        }
        if (!arr.get(2).isJsonPrimitive() || !arr.get(2).getAsJsonPrimitive().isString()) {
            return;
        }
        String tag = arr.get(2).getAsString();
        Matcher m = BRACKET_HERO.matcher(tag);
        if (!m.find()) {
            return;
        }
        String heroName = m.group(1).trim();
        if (verboseLog) {
            logger.write("[武将2200] 部队标签=" + tag + " → " + heroName
                    + " (标签无名卡牌ID，靠 5210/官网库解析)");
        }
    }

    private void parse2100(String json, boolean verboseLog) {
        JsonElement root = JsonParser.parseString(json);
        if (!root.isJsonArray() || root.getAsJsonArray().isEmpty()) {
            return;
        }
        JsonArray arr = root.getAsJsonArray();
        if (arr.get(0).isJsonArray()) {
            return;
        }
        if (arr.size() <= H2100_IDX_TYPE_ID_B) {
            return;
        }
        Long typeIdA = asLong(arr.get(H2100_IDX_TYPE_ID_A));
        Long typeIdB = asLong(arr.get(H2100_IDX_TYPE_ID_B));
        Integer level = asInt(arr.get(H2100_IDX_LEVEL));
        if (typeIdA == null || !typeIdA.equals(typeIdB)) {
            return;
        }
        // 仅查询，不自动学习
        String name = resolveName(typeIdA);
        if (catalogService.findHero(typeIdA).isEmpty()) {
            trackUnknown(typeIdA);
        }
        if (verboseLog) {
            logger.write("[武将2100] 部队 typeId=" + typeIdA
                    + (level != null ? " Lv" + level : "")
                    + " → " + name);
        }
    }

    private void parse6314HeroGroups(String json, boolean verboseLog) {
        if (!verboseLog) {
            return;
        }
        try {
            JsonArray root = JsonParser.parseString(json).getAsJsonArray();
            for (JsonElement item : root) {
                if (!item.isJsonArray()) {
                    continue;
                }
                JsonArray group = item.getAsJsonArray();
                if (group.size() < 3) {
                    continue;
                }
                Long leadId = asLong(group.get(0));
                Long commanderTypeId = asLong(group.get(1));
                if (commanderTypeId != null && catalogService.findHero(commanderTypeId).isEmpty()) {
                    trackUnknown(commanderTypeId);
                }
                String idList = group.get(2).isJsonPrimitive() ? group.get(2).getAsString() : "";
                String commanderName = commanderTypeId != null ? resolveName(commanderTypeId) : "-";
                int idCount = idList.isBlank() ? 0 : idList.split(",").length;
                String resolved;
                if (idCount > 0 && idCount <= 5) {
                    resolved = resolveIdCsv(idList);
                } else if (idCount > 5) {
                    resolved = "候选池" + idCount + "项";
                } else {
                    resolved = "(空槽)";
                }
                logger.write("[武将6314] 槽位=" + leadId + " 主将=" + formatHero(commanderTypeId)
                        + " | " + resolved);
            }
        } catch (Exception ignored) {
        }
    }

    private String formatHero(Long id) {
        if (id == null) {
            return "-";
        }
        return id + "->" + resolveName(id);
    }

    public String resolveIdCsv(String csv) {
        if (csv == null || csv.isBlank()) {
            return "";
        }
        List<String> parts = new ArrayList<>();
        for (String token : csv.split(",")) {
            token = token.trim();
            if (token.isEmpty()) {
                continue;
            }
            try {
                long id = Long.parseLong(token);
                parts.add(formatHero(id));
            } catch (NumberFormatException e) {
                parts.add(token);
            }
        }
        return String.join(", ", parts);
    }

    /**
     * 解析顺序：官网 stzb_heroes → hero_reference 补充 → 未知
     */
    public String resolveName(long heroId) {
        String catalogName = catalogService.resolveHeroName(heroId);
        if (catalogName != null) {
            return catalogName;
        }
        return heroReferenceRepository.findById(heroId)
                .map(HeroReference::getHeroName)
                .orElse("未知(" + heroId + ")");
    }

    public Map<String, Object> lookupIds(List<Long> ids) {
        // 优先走官网库
        Map<String, Object> catalogResult = catalogService.lookupHeroIds(ids);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> list = (List<Map<String, Object>>) catalogResult.get("heroes");
        for (Map<String, Object> item : list) {
            if (Boolean.TRUE.equals(item.get("known"))) {
                continue;
            }
            Long id = ((Number) item.get("hero_id")).longValue();
            heroReferenceRepository.findById(id).ifPresent(ref -> {
                item.put("hero_name", ref.getHeroName());
                item.put("known", true);
                item.put("source", ref.getSource());
                item.remove("note");
            });
        }
        catalogResult.put("known_count", list.stream().filter(m -> Boolean.TRUE.equals(m.get("known"))).count());
        return catalogResult;
    }

    public List<HeroReference> listAll() {
        return heroReferenceRepository.findAllByOrderByHeroIdAsc();
    }

    public Optional<HeroReference> findById(long heroId) {
        return heroReferenceRepository.findById(heroId);
    }

    /** 优先返回官网武将详情 */
    public Map<String, Object> getHeroView(long heroId) {
        Map<String, Object> detail = catalogService.getHeroDetail(heroId);
        if (detail != null) {
            return detail;
        }
        return findById(heroId).map(ref -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", ref.getHeroId());
            m.put("name", ref.getHeroName());
            m.put("source", ref.getSource());
            m.put("level", ref.getLevel());
            m.put("note", "来自学习表，非官网卡牌");
            return m;
        }).orElse(null);
    }

    public Map<String, Object> getUnknownTypeIds() {
        reconcileUnknownSet();
        List<Long> sorted = unknownTypeIds.stream().sorted().toList();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("unknown_ids", sorted);
        result.put("count", sorted.size());
        result.put("catalog", catalogService.catalogStats());
        result.put("hint", "这些多半是 runtime typeId，官网 stzb_heroes 无对应；卡牌ID(100xxx)应直接查库");
        return result;
    }

    private void trackUnknown(long typeId) {
        if (typeId <= 0) {
            return;
        }
        if (catalogService.findHero(typeId).isPresent()
                || heroReferenceRepository.findById(typeId).isPresent()) {
            unknownTypeIds.remove(typeId);
            return;
        }
        unknownTypeIds.add(typeId);
    }

    private void reconcileUnknownSet() {
        unknownTypeIds.removeIf(id ->
                catalogService.findHero(id).isPresent()
                        || heroReferenceRepository.findById(id).isPresent());
    }

    private static Long asLong(JsonElement el) {
        if (el == null || !el.isJsonPrimitive()) {
            return null;
        }
        try {
            return el.getAsLong();
        } catch (Exception e) {
            return null;
        }
    }

    private static Integer asInt(JsonElement el) {
        Long v = asLong(el);
        return v == null ? null : v.intValue();
    }

    static boolean looksLikeHeroDefaultName(String name) {
        if (name == null || name.isBlank()) {
            return false;
        }
        if (name.contains("丨") || name.contains("#") || name.contains("·")
                || name.contains("(") || name.contains(")") || name.contains("【")) {
            return false;
        }
        if (name.contains("要塞") || name.contains("系统") || name.endsWith("军")
                || name.endsWith("营") || name.contains("精锐")) {
            return false;
        }
        return HERO_DEFAULT_NAME.matcher(name).matches();
    }
}
