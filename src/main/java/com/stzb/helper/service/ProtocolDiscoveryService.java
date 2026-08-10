package com.stzb.helper.service;

import com.stzb.helper.global.GlobalVariables;
import com.stzb.helper.global.LogWriter;
import com.stzb.helper.parse.DataParser;
import com.stzb.helper.parse.LandProtocolParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProtocolDiscoveryService {

    private static final LogWriter logger = LogWriter.getInstance();
    private static final int MAX_PREVIEW = 500;
    private static final int MAX_STORED_JSON = 200_000;
    /** 相同内容重复推送时，至少间隔这么久才再打一次摘要日志 */
    private static final long REPEAT_SUMMARY_MS = 300_000;

    private final Map<Integer, AtomicLong> cmdCounts = new ConcurrentHashMap<>();
    private final Map<Integer, ProtocolSample> lastSamples = new ConcurrentHashMap<>();
    /** key=cmdId|contentHash|len，跨网卡/双向流去重 */
    private final Map<String, RepeatLogState> repeatLogStates = new ConcurrentHashMap<>();
    private final Map<Integer, LandProtocolParser.LandCaptureInfo> landByWid = new ConcurrentHashMap<>();
    private final Map<String, LandProtocolParser.LandCaptureInfo> landByCoord = new ConcurrentHashMap<>();
    private final Map<Integer, LandProtocolParser.LandCaptureInfo> landByPos = new ConcurrentHashMap<>();

    @Autowired
    private HeroDictionaryService heroDictionaryService;

    public void capture(int cmdId, byte[] buf, String srcIP, String dstIP) {
        cmdCounts.computeIfAbsent(cmdId, k -> new AtomicLong()).incrementAndGet();

        byte type = buf[12];
        byte[] decoded = DataParser.decodeGamePayload(buf);
        if (decoded.length == 0) {
            decoded = Arrays.copyOfRange(buf, 17, buf.length);
        }

        String text = new String(decoded);
        boolean isJson = isLikelyJson(text);
        String preview = isJson
                ? (text.length() > MAX_PREVIEW ? text.substring(0, MAX_PREVIEW) + "..." : text)
                : hexPreview(decoded, 120);

        ProtocolSample sample = new ProtocolSample();
        sample.cmdId = cmdId;
        sample.dataType = type;
        sample.length = decoded.length;
        sample.preview = preview;
        sample.isJson = isJson;
        sample.capturedAt = System.currentTimeMillis() / 1000;
        sample.srcIp = srcIP;
        sample.dstIp = dstIP;
        if (isJson && text.length() <= MAX_STORED_JSON) {
            sample.rawJson = text;
        } else if (!isJson) {
            sample.hexPreview = hexPreview(decoded, 256);
        }
        lastSamples.put(cmdId, sample);

        boolean shouldLog = GlobalVariables.WebExVar.protocolDiscoveryLogEnabled
                && shouldLogDiscovery(cmdId, text);
        if (shouldLog) {
            logger.write("[协议发现] cmdId=" + cmdId + ", 类型=" + type + ", 解密后长度=" + decoded.length
                    + ", JSON=" + isJson + ", 预览=" + preview.replace('\n', ' '));
        }

        if (isJson) {
            parseKnownLandProtocol(cmdId, text, shouldLog);
            // 武将协议日志跟随协议发现开关；数据仍可静默学习/解析
            heroDictionaryService.tryLearnFromProtocol(cmdId, text, shouldLog);
        }
    }

    /** 内容不变时只打首次日志；后台定时同步包会被静音 */
    boolean shouldLogDiscovery(int cmdId, String text) {
        String key = dedupeKey(cmdId, text);
        long now = System.currentTimeMillis();
        RepeatLogState state = repeatLogStates.computeIfAbsent(key, k -> new RepeatLogState());
        synchronized (state) {
            if (state.loggedOnce) {
                state.suppressedCount++;
                if (now - state.lastSummaryAt >= REPEAT_SUMMARY_MS) {
                    state.lastSummaryAt = now;
                    if (GlobalVariables.WebExVar.protocolDiscoveryLogEnabled) {
                        logger.write("[协议发现] cmdId=" + cmdId + " 相同推送已静音 "
                                + state.suppressedCount + " 次(游戏后台定时同步，非你操作)");
                    }
                    state.suppressedCount = 0;
                }
                return false;
            }
            state.loggedOnce = true;
            state.lastSummaryAt = now;
            return true;
        }
    }

    private static String dedupeKey(int cmdId, String text) {
        if (text == null) {
            return cmdId + "|0|0";
        }
        return cmdId + "|" + text.length() + "|" + text.hashCode();
    }

    private void parseKnownLandProtocol(int cmdId, String json, boolean shouldLog) {
        LandProtocolParser.LandCaptureInfo info = LandProtocolParser.parse(cmdId, json);
        if (info == null) {
            return;
        }
        info.capturedAt = System.currentTimeMillis() / 1000;

        if (info.wid != null) {
            landByWid.put(info.wid, info);
        }
        if (info.pos != null) {
            landByPos.put(info.pos, info);
        }
        if (info.coordKey != null) {
            landByCoord.put(info.coordKey, info);
        }

        if (!shouldLog) {
            return;
        }
        if (cmdId == 21) {
            logger.write("【要塞21】名称=" + nv(info.buildingName)
                    + " | 归属=" + nv(info.ownerName)
                    + " | 同盟=" + nv(info.allianceName)
                    + " | 坐标=" + nv(info.x) + "," + nv(info.y)
                    + " | 占用槽位=" + nv(info.garrisonSlotUsed)
                    + " | 队伍数组=" + info.teams.size());
        } else if (cmdId == 949) {
            logger.write("【土地949】wid=" + nv(info.wid)
                    + " | 归属=" + nv(info.ownerName)
                    + " | 区域=" + nv(info.regionName)
                    + " | 坐标串=" + nv(info.coordText)
                    + " | 驻守=" + nv(info.garrisonInfo));
        }
    }

    private static String nv(Object v) {
        return v == null ? "-" : String.valueOf(v);
    }

    private static boolean isLikelyJson(String text) {
        if (text == null || text.isBlank()) {
            return false;
        }
        char first = text.trim().charAt(0);
        return first == '{' || first == '[';
    }

    private static String hexPreview(byte[] data, int maxBytes) {
        int len = Math.min(data.length, maxBytes);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < len; i++) {
            sb.append(String.format("%02X ", data[i] & 0xFF));
        }
        if (data.length > maxBytes) {
            sb.append("...");
        }
        return sb.toString().trim();
    }

    public Map<String, Object> listProtocols() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Map.Entry<Integer, AtomicLong> e : cmdCounts.entrySet()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("cmd_id", e.getKey());
            item.put("count", e.getValue().get());
            ProtocolSample sample = lastSamples.get(e.getKey());
            if (sample != null) {
                item.put("last_preview", sample.preview);
                item.put("last_at", sample.capturedAt);
            }
            list.add(item);
        }
        list.sort((a, b) -> Long.compare((Long) b.get("count"), (Long) a.get("count")));
        Map<String, Object> result = new HashMap<>();
        result.put("protocols", list);
        result.put("known_parsed", List.of(103, 92, 3686, 21, 949));
        result.put("catalog", "武将/战法/宝物查 stzb_heroes|stzb_skills|stzb_gears");
        return result;
    }

    public Map<String, Object> getProtocolLatest(int cmdId) {
        ProtocolSample sample = lastSamples.get(cmdId);
        if (sample == null) {
            return null;
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("cmd_id", sample.cmdId);
        result.put("data_type", sample.dataType);
        result.put("length", sample.length);
        result.put("preview", sample.preview);
        result.put("is_json", sample.isJson);
        result.put("captured_at", sample.capturedAt);
        result.put("src_ip", sample.srcIp);
        result.put("dst_ip", sample.dstIp);
        if (sample.rawJson != null) {
            result.put("raw_json", sample.rawJson);
        }
        if (sample.hexPreview != null) {
            result.put("hex_preview", sample.hexPreview);
        }
        result.put("decode_hint", sample.dataType == 5
                ? "类型5: XOR152(buf[13..]) -> zlib解压"
                : "类型3: zlib解压(buf[17..])");
        result.put("land_protocol_hint", landProtocolHint(sample.cmdId));
        return result;
    }

    private static String landProtocolHint(int cmdId) {
        return switch (cmdId) {
            case 21 -> "疑似要塞/建筑详情(点击要塞时出现)";
            case 949 -> "疑似土地/主城详情(点击主城/土地时出现)";
            case 4159 -> "要塞列表/名称索引(点击驻守或要塞面板时出现)";
            case 6317 -> "建筑wid(点击地图建筑/驻守入口时出现，非武将详情)";
            case 6314 -> "驻守编组: 主将ID查 stzb_heroes(卡牌) 或显示未知(runtime)";
            case 2200 -> "msgType=1玩家状态；msgType=2【魏·武将·骑】标签";
            case 2100 -> "部队详情: typeId 优先查 stzb_heroes";
            case 90006, 5210 -> "选中武将/队伍: 卡牌ID直接查 stzb_heroes";
            default -> "";
        };
    }

    public Map<String, Object> getLandInfo(Integer wid, Integer pos, Integer x, Integer y) {
        LandProtocolParser.LandCaptureInfo info = null;
        if (wid != null) {
            info = landByWid.get(wid);
        }
        if (info == null && pos != null) {
            info = landByPos.get(pos);
        }
        if (info == null && x != null && y != null) {
            info = landByCoord.get(x + "," + y);
            if (info == null) {
                info = landByPos.get(x * 10000 + y);
            }
        }
        if (info == null) {
            return null;
        }
        return info.toMap(true);
    }

    public Map<String, Object> getLandTeams(Integer pos) {
        if (pos == null) {
            List<Map<String, Object>> all = new ArrayList<>();
            for (LandProtocolParser.LandCaptureInfo record : landByPos.values()) {
                all.add(record.toMap(false));
            }
            all.sort((a, b) -> Long.compare((Long) b.get("captured_at"), (Long) a.get("captured_at")));
            Map<String, Object> result = new HashMap<>();
            result.put("count", all.size());
            result.put("lands", all);
            return result;
        }

        Map<String, Object> info = getLandInfo(null, pos, null, null);
        if (info == null && pos != null) {
            info = getLandInfo(pos, null, null, null);
        }
        return info;
    }

    private static class ProtocolSample {
        int cmdId;
        int dataType;
        int length;
        String preview;
        String rawJson;
        String hexPreview;
        boolean isJson;
        long capturedAt;
        String srcIp;
        String dstIp;
    }

    private static class RepeatLogState {
        boolean loggedOnce;
        long lastSummaryAt;
        long suppressedCount;
    }
}
