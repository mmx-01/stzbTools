package com.stzb.helper.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.stzb.helper.global.LogWriter;
import com.stzb.helper.model.HeroReference;
import com.stzb.helper.model.HeroReferenceRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@org.springframework.context.annotation.DependsOn("heroSeedService")
public class HeroDictionaryService {

    private static final LogWriter logger = LogWriter.getInstance();
    /** 武将默认名：纯中文 2~6 字 */
    private static final Pattern HERO_DEFAULT_NAME = Pattern.compile("^[\\u4e00-\\u9fa5]{2,6}$");
    /** 【吴·太史慈·弓】 */
    private static final Pattern BRACKET_HERO = Pattern.compile("【[^·]*·([^·]+)·[^】]*】");
    private static final int H2100_IDX_LEVEL = 7;
    private static final int H2100_IDX_TYPE_ID_A = 9;
    private static final int H2100_IDX_TYPE_ID_B = 16;
    private static final long PENDING_CLICK_MS = 8000;

    @Autowired
    private HeroReferenceRepository heroReferenceRepository;

    @Autowired
    private HeroSeedService heroSeedService;

    /** 点武将卡时 90006/5210 会先带上类型 ID */
    private final AtomicReference<PendingHeroClick> pendingHeroClick = new AtomicReference<>();
    /** 2200【·名·】标签 ↔ 2100 typeId 配对 */
    private final AtomicReference<PendingBracketHero> pendingBracket = new AtomicReference<>();
    private final AtomicReference<Pending2100TypeId> pending2100Type = new AtomicReference<>();
    /** 见过但尚未知道名称的 typeId */
    private final Set<Long> unknownTypeIds = ConcurrentHashMap.newKeySet();

    private record PendingHeroClick(long heroTypeId, long atMs) {
    }

    private record PendingBracketHero(String name, long atMs) {
    }

    private record Pending2100TypeId(long typeId, Integer level, long atMs) {
    }

    @PostConstruct
    public void importBuiltinSeed() {
        int n = 0;
        for (Map.Entry<Long, String> e : heroSeedService.allSeeds().entrySet()) {
            if (learn(e.getKey(), e.getValue(), "seed:builtin", null, null, null, null) != null) {
                n++;
            }
        }
        reconcileUnknownSet();
        if (n > 0) {
            logger.write("[武将字典] 内置表入库 " + n + " 条");
        }
    }

    @Transactional
    public HeroReference learn(long heroId, String heroName, String source, Integer sourceCmdId,
                               Integer level, Integer star, String rawHint) {
        if (!looksLikeHeroTypeId(heroId) || heroName == null || heroName.isBlank()
                || !looksLikeHeroDefaultName(heroName) || !isTrustedLearnSource(source)) {
            return null;
        }

        Optional<HeroReference> existingOpt = heroReferenceRepository.findById(heroId);
        HeroReference ref = existingOpt.orElseGet(HeroReference::new);
        boolean isNew = ref.getHeroId() == null;
        boolean nameChanged = !heroName.equals(ref.getHeroName());

        ref.setHeroId(heroId);
        ref.setHeroName(heroName.trim());
        ref.setSource(source);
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

        if (isNew || nameChanged) {
            logger.write("[武将字典] 已学习 heroId=" + heroId + " name=" + heroName
                    + (level != null ? " Lv" + level : "")
                    + " source=" + source + (sourceCmdId != null ? " cmdId=" + sourceCmdId : ""));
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
                    /* 禁止协议盲配对，仅 seed/book/2200/手动 入库 */
                }
            }
        } catch (Exception ignored) {
        }
    }

    @Transactional
    public void learnFromBookData(long heroId, String heroName) {
        learn(heroId, heroName, "book_data", 3686, null, null, null);
    }

    @Transactional
    public int purgeInvalidEntries() {
        List<HeroReference> all = heroReferenceRepository.findAll();
        int removed = 0;
        for (HeroReference ref : all) {
            if (shouldPurge(ref)) {
                heroReferenceRepository.delete(ref);
                removed++;
            }
        }
        reconcileUnknownSet();
        reimportBuiltinSeed();
        logger.write("[武将字典] 清理 " + removed + " 条，保留 "
                + heroReferenceRepository.count() + " 条可信记录");
        return removed;
    }

    /** 仅允许：内置表、主公簿、手动、2200标签配对 */
    private static boolean isTrustedLearnSource(String source) {
        if (source == null) {
            return false;
        }
        if (source.startsWith("seed:") || "book_data".equals(source) || "manual".equals(source)) {
            return true;
        }
        return source.contains("2200");
    }

    private boolean shouldPurge(HeroReference ref) {
        if (!looksLikeHeroTypeId(ref.getHeroId())) {
            return true;
        }
        if (!looksLikeHeroDefaultName(ref.getHeroName())) {
            return true;
        }
        return !isTrustedLearnSource(ref.getSource());
    }

    public void reimportBuiltinSeed() {
        for (Map.Entry<Long, String> e : heroSeedService.allSeeds().entrySet()) {
            learn(e.getKey(), e.getValue(), "seed:builtin", null, null, null, null);
        }
        reconcileUnknownSet();
    }

    /** 90006/5210: 选中武将 [typeId] 或 [typeId, [[三将...], ...]] */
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
        if (heroTypeId == null || !looksLikeHeroTypeId(heroTypeId)) {
            return;
        }

        String seedName = heroSeedService.lookup(heroTypeId);
        if (seedName != null) {
            correlateLearn(heroTypeId, seedName, null, "seed:" + cmdId, cmdId, verboseLog);
            return;
        }

        long now = System.currentTimeMillis();
        pendingHeroClick.set(new PendingHeroClick(heroTypeId, now));
        if (verboseLog) {
            logger.write("[武将" + cmdId + "] 选中 typeId=" + heroTypeId
                    + " (名称请靠 hero_seed.json / 2200标签 / 手动补录)");
        }
    }

    private void parse5210Team(JsonArray arr, boolean verboseLog) {
        Long leadId = asLong(arr.get(0));
        if (arr.get(1).isJsonArray() && !arr.get(1).getAsJsonArray().isEmpty()) {
            JsonArray team = arr.get(1).getAsJsonArray().get(0).getAsJsonArray();
            List<Long> ids = new ArrayList<>();
            for (JsonElement el : team) {
                Long id = asLong(el);
                if (id != null && looksLikeHeroTypeId(id)) {
                    ids.add(id);
                    trackUnknown(id);
                    String seedName = heroSeedService.lookup(id);
                    if (seedName != null) {
                        correlateLearn(id, seedName, null, "seed:5210", 5210, verboseLog);
                    }
                }
            }
            if (verboseLog && !ids.isEmpty()) {
                List<String> resolved = new ArrayList<>();
                for (Long id : ids) {
                    resolved.add(id + "->" + resolveName(id));
                }
                logger.write("[武将5210] 队伍 lead=" + leadId + " 三将=" + String.join(", ", resolved));
            }
        }
    }

    private void parse2200(String json, boolean verboseLog) {
        JsonArray arr = JsonParser.parseString(json).getAsJsonArray();
        if (arr.isEmpty()) {
            return;
        }
        int msgType = arr.get(0).getAsInt();
        if (msgType != 2 || arr.size() < 3) {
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
        if (!looksLikeHeroDefaultName(heroName)) {
            return;
        }

        long now = System.currentTimeMillis();
        Pending2100TypeId typePending = pending2100Type.get();
        if (typePending != null && now - typePending.atMs <= PENDING_CLICK_MS) {
            pending2100Type.compareAndSet(typePending, null);
            correlateLearn(typePending.typeId, heroName, typePending.level,
                    "protocol:2100+2200", 2200, verboseLog);
            return;
        }

        pendingBracket.set(new PendingBracketHero(heroName, now));
        if (verboseLog) {
            logger.write("[武将2200] 标签=" + tag + " → " + heroName + "，等待2100 typeId...");
        }
    }

    private void correlateLearn(long typeId, String name, Integer level, String source,
                                int sourceCmdId, boolean verboseLog) {
        HeroReference ref = learn(typeId, name, source, sourceCmdId, level, null, null);
        unknownTypeIds.remove(typeId);
        if (verboseLog && ref != null) {
            logger.write("[武将配对] typeId=" + typeId + " 名称=" + name
                    + (level != null ? " Lv" + level : "") + " (" + source + ")");
        }
    }

    private void trackUnknown(long typeId) {
        if (!looksLikeHeroTypeId(typeId)) {
            return;
        }
        if (heroReferenceRepository.findById(typeId).isPresent()) {
            unknownTypeIds.remove(typeId);
            return;
        }
        if (heroSeedService.lookup(typeId) != null) {
            unknownTypeIds.remove(typeId);
            return;
        }
        unknownTypeIds.add(typeId);
    }

    private void reconcileUnknownSet() {
        unknownTypeIds.removeIf(id ->
                heroReferenceRepository.findById(id).isPresent()
                        || heroSeedService.lookup(id) != null);
    }

    private void parse2100(String json, boolean verboseLog) {
        JsonElement root = JsonParser.parseString(json);
        if (!root.isJsonArray()) {
            return;
        }
        JsonArray arr = root.getAsJsonArray();
        if (arr.isEmpty()) {
            return;
        }

        if (arr.get(0).isJsonArray()) {
            parse2100TeamFormat(arr, json, verboseLog);
            return;
        }

        parse2100FlatHeroCard(arr, json, verboseLog);
    }

    /**
     * 扁平 2100（部队/驻守/武将详情）:
     * idx9=typeId, idx15=默认名(驻守视图常为空), idx16=typeId
     */
    private void parse2100FlatHeroCard(JsonArray arr, String raw, boolean verboseLog) {
        if (arr.size() <= H2100_IDX_TYPE_ID_B) {
            return;
        }

        Long typeIdA = asLong(arr.get(H2100_IDX_TYPE_ID_A));
        Long typeIdB = asLong(arr.get(H2100_IDX_TYPE_ID_B));
        Integer level = asInt(arr.get(H2100_IDX_LEVEL));

        if (typeIdA == null || !typeIdA.equals(typeIdB)) {
            if (verboseLog) {
                logger.write("[武将2100] typeId不一致 idx9=" + typeIdA + " idx16=" + typeIdB);
            }
            return;
        }

        long typeId = typeIdA;
        long now = System.currentTimeMillis();

        String seedName = heroSeedService.lookup(typeId);
        if (seedName != null) {
            correlateLearn(typeId, seedName, level, "seed:2100", 2100, verboseLog);
            return;
        }

        PendingHeroClick clickPending = pendingHeroClick.get();
        boolean clickValid = clickPending != null && now - clickPending.atMs <= PENDING_CLICK_MS;
        if (clickValid) {
            pendingHeroClick.compareAndSet(clickPending, null);
        }

        // 路径1: 2200 标签（2100 先到）
        PendingBracketHero bracket = pendingBracket.get();
        if (bracket != null && now - bracket.atMs <= PENDING_CLICK_MS) {
            pendingBracket.compareAndSet(bracket, null);
            correlateLearn(typeId, bracket.name, level, "protocol:2100+2200", 2100, verboseLog);
            return;
        }

        // 路径2: 等待 2200 标签（2200 后到）
        pending2100Type.set(new Pending2100TypeId(typeId, level, now));
        trackUnknown(typeId);

        if (verboseLog) {
            logger.write("[武将2100] 部队 typeId=" + typeId + (level != null ? " Lv" + level : "")
                    + " (未知武将；GET /api/hero/unknown 查看待补录，或 POST /api/hero 手动添加)");
        }
    }

    /** 地图部队等嵌套格式，暂不自动学习，避免误配 */
    private void parse2100TeamFormat(JsonArray arr, String raw, boolean verboseLog) {
        if (verboseLog) {
            logger.write("[武将2100] 嵌套部队包(非点卡详情)，跳过自动学习");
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
                if (commanderTypeId != null) {
                    trackUnknown(commanderTypeId);
                }
                String idList = group.get(2).isJsonPrimitive() ? group.get(2).getAsString() : "";
                String commanderName = commanderTypeId != null ? resolveName(commanderTypeId) : "-";
                int idCount = idList.isBlank() ? 0 : idList.split(",").length;
                String resolved;
                if (idCount > 0 && idCount <= 5) {
                    resolved = resolveIdCsv(idList);
                } else if (idCount > 5) {
                    resolved = "候选池" + idCount + "项(多为战法/关联ID，非单队三将)";
                } else {
                    resolved = "(空槽)";
                }
                logger.write("[武将6314] 槽位=" + leadId + " 主将typeId=" + commanderTypeId
                        + "->" + commanderName + " | " + resolved);
            }
        } catch (Exception ignored) {
        }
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
                if (looksLikeHeroTypeId(id)) {
                    parts.add(id + "->" + resolveName(id));
                } else {
                    parts.add(id + "->(非武将ID)");
                }
            } catch (NumberFormatException e) {
                parts.add(token);
            }
        }
        return String.join(", ", parts);
    }

    public String resolveName(long heroId) {
        if (!looksLikeHeroTypeId(heroId)) {
            return "非武将ID(" + heroId + ")";
        }
        return heroReferenceRepository.findById(heroId)
                .map(HeroReference::getHeroName)
                .orElseGet(() -> {
                    String seed = heroSeedService.lookup(heroId);
                    return seed != null ? seed : "未知(" + heroId + ")";
                });
    }

    public Map<String, Object> lookupIds(List<Long> ids) {
        Map<String, Object> result = new LinkedHashMap<>();
        List<Map<String, Object>> list = new ArrayList<>();
        for (Long id : ids) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("hero_id", id);
            if (!looksLikeHeroTypeId(id)) {
                item.put("hero_name", null);
                item.put("known", false);
                item.put("note", "不像武将类型ID(应为1000~200000)");
            } else {
                heroReferenceRepository.findById(id).ifPresentOrElse(ref -> {
                    item.put("hero_name", ref.getHeroName());
                    item.put("known", true);
                    item.put("source", ref.getSource());
                }, () -> {
                    item.put("hero_name", null);
                    item.put("known", false);
                });
            }
            list.add(item);
        }
        result.put("heroes", list);
        result.put("total", list.size());
        result.put("known_count", list.stream().filter(m -> Boolean.TRUE.equals(m.get("known"))).count());
        return result;
    }

    public List<HeroReference> listAll() {
        return heroReferenceRepository.findAllByOrderByHeroIdAsc();
    }

    public Optional<HeroReference> findById(long heroId) {
        return heroReferenceRepository.findById(heroId);
    }

    public Map<String, Object> getUnknownTypeIds() {
        reconcileUnknownSet();
        List<Long> sorted = unknownTypeIds.stream().sorted().toList();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("unknown_ids", sorted);
        result.put("count", sorted.size());
        result.put("hint", "可 POST /api/hero {\"hero_id\":15875,\"hero_name\":\"xxx\"} 补录");
        return result;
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

    private static String asHeroDefaultName(JsonElement el) {
        if (el == null || !el.isJsonPrimitive() || !el.getAsJsonPrimitive().isString()) {
            return null;
        }
        String s = el.getAsString().trim();
        return looksLikeHeroDefaultName(s) ? s : null;
    }

    static boolean looksLikeHeroTypeId(long id) {
        return id >= 1000 && id <= 200_000;
    }

    static boolean looksLikeHeroDefaultName(String name) {
        if (name == null || name.isBlank()) {
            return false;
        }
        if (name.contains("丨") || name.contains("#") || name.contains("·")
                || name.contains("(") || name.contains(")") || name.contains("【")
                || name.contains("{") || name.contains("}")) {
            return false;
        }
        if (name.contains("要塞") || name.contains("系统") || name.contains("邮件")
                || name.contains("战报") || name.contains("跪求") || name.contains("配将")
                || name.contains("分享") || name.contains("来杯") || name.contains("冰雪")
                || name.contains("纳新") || name.contains("互赞") || name.contains("快哉")) {
            return false;
        }
        if (name.endsWith("军") || name.endsWith("营") || name.endsWith("队")
                || name.endsWith("旅") || name.endsWith("卫") || name.endsWith("精锐")
                || name.endsWith("北军") || name.endsWith("霸王军")) {
            return false;
        }
        if (name.contains("精锐") || name.contains("守军") || name.contains("贼兵")) {
            return false;
        }
        if (name.contains("亭亭") || name.contains("来了") || name.contains("刚健")
                || name.contains("铸剑")) {
            return false;
        }
        return HERO_DEFAULT_NAME.matcher(name).matches();
    }
}
