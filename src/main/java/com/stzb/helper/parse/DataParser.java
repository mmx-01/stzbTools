package com.stzb.helper.parse;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.stzb.helper.global.GlobalVariables;
import com.stzb.helper.global.LogWriter;
import com.stzb.helper.model.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.InflaterInputStream;

public class DataParser {

    private static final Gson gson = new Gson();
    private static final LogWriter logger = LogWriter.getInstance();

    public static boolean isZlibData(byte[] data) {
        return data != null && data.length >= 2 && (data[0] & 0xFF) == 0x78;
    }

    public static byte[] parseZlibData(byte[] data) {
        if (!isZlibData(data)) {
            return data;
        }
        try (ByteArrayInputStream bais = new ByteArrayInputStream(data);
             InflaterInputStream inflater = new InflaterInputStream(bais);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int len;
            while ((len = inflater.read(buffer)) != -1) {
                baos.write(buffer, 0, len);
            }
            return baos.toByteArray();
        } catch (Exception e) {
            logger.write("解压zlib数据失败: " + e.getMessage());
            return new byte[0];
        }
    }

    public static byte[] decodeType5Bytes(byte[] data) {
        if (data.length > 0 && data[0] == 5) {
            byte[] result = new byte[data.length - 1];
            for (int i = 1; i < data.length; i++) {
                result[i - 1] = (byte) (data[i] ^ 152);
            }
            return result;
        }
        return new byte[0];
    }

    public static String decodeType5(byte[] data) {
        byte[] decoded = decodeType5Bytes(data);
        if (decoded.length == 0) {
            return "";
        }
        return new String(decoded);
    }

    public static byte[] decodeGamePayload(byte[] buf) {
        if (buf == null || buf.length <= 17) {
            return new byte[0];
        }
        byte type = buf[12];
        if (type == 5) {
            return parseZlibData(decodeType5Bytes(Arrays.copyOfRange(buf, 12, buf.length)));
        }
        if (type == 3) {
            return parseZlibData(Arrays.copyOfRange(buf, 17, buf.length));
        }
        return Arrays.copyOfRange(buf, 17, buf.length);
    }

    public static byte[] decodeBookPayload(byte[] buf) {
        return decodeGamePayload(buf);
    }

    public static JsonObject extractBookDataObject(byte[] data) {
        if (data == null || data.length == 0) {
            return null;
        }
        return extractBookDataObject(new String(data));
    }

    public static JsonObject extractBookDataObject(String jsonStr) {
        if (jsonStr == null || jsonStr.isBlank()) {
            return null;
        }
        try {
            JsonElement element = JsonParser.parseString(jsonStr.trim());
            return extractBookDataObject(element);
        } catch (Exception e) {
            return null;
        }
    }

    private static JsonObject extractBookDataObject(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (element.isJsonObject()) {
            JsonObject obj = element.getAsJsonObject();
            return isBookData(obj) ? obj : null;
        }
        if (element.isJsonArray()) {
            JsonArray arr = element.getAsJsonArray();
            for (int i = arr.size() - 1; i >= 0; i--) {
                JsonElement item = arr.get(i);
                if (item.isJsonObject()) {
                    JsonObject obj = item.getAsJsonObject();
                    if (isBookData(obj)) {
                        return obj;
                    }
                } else if (item.isJsonPrimitive() && item.getAsJsonPrimitive().isString()) {
                    JsonObject nested = extractBookDataObject(item.getAsString());
                    if (nested != null) {
                        return nested;
                    }
                }
            }
        }
        if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
            return extractBookDataObject(element.getAsString());
        }
        return null;
    }

    public static boolean isBookData(JsonObject obj) {
        return obj != null && (obj.has("log") || obj.has("server") || obj.has("personal"));
    }

    public static class BookBindInfo {
        private String roleName = "";
        private String server = "";

        public String getRoleName() {
            return roleName;
        }

        public String getServer() {
            return server;
        }
    }

    public static BookBindInfo extractBookBindInfo(byte[] data) {
        JsonObject dataMap = extractBookDataObject(data);
        if (dataMap == null) {
            return null;
        }

        BookBindInfo info = new BookBindInfo();
        if (dataMap.has("log")) {
            JsonObject logData = dataMap.getAsJsonObject("log");
            if (logData.has("role_name")) {
                info.roleName = logData.get("role_name").getAsString();
            }
        }
        if (dataMap.has("server")) {
            JsonElement serverElement = dataMap.get("server");
            if (serverElement.isJsonArray()) {
                JsonArray serverArr = serverElement.getAsJsonArray();
                if (!serverArr.isEmpty()) {
                    info.server = serverArr.get(0).getAsString();
                }
            } else if (serverElement.isJsonPrimitive()) {
                info.server = serverElement.getAsString();
            }
        }
        return info;
    }

    public static BookData buildBookData(byte[] data, String gameServerIp, String localIp) {
        JsonObject dataMap = extractBookDataObject(data);
        if (dataMap == null) {
            return null;
        }

        BookData book = new BookData();
        book.setRawJson(new String(data));
        book.setGameServerIp(gameServerIp);
        book.setLocalIp(localIp);
        book.setCapturedAt(System.currentTimeMillis() / 1000);

        if (dataMap.has("area_rank_title") && !dataMap.get("area_rank_title").isJsonNull()) {
            book.setAreaRankTitle(jsonElementToString(dataMap.get("area_rank_title")));
        }

        if (dataMap.has("server")) {
            JsonElement serverElement = dataMap.get("server");
            book.setServerInfo(gson.toJson(serverElement));
            if (serverElement.isJsonArray()) {
                JsonArray server = serverElement.getAsJsonArray();
                if (server.size() > 0) book.setServer(jsonElementToString(server.get(0)));
                if (server.size() > 1) book.setServerRegion(jsonElementToInt(server.get(1)));
                if (server.size() > 2) book.setServerNumber(jsonElementToInt(server.get(2)));
                if (server.size() > 3) book.setServerSeasonType(jsonElementToInt(server.get(3)));
            } else {
                book.setServer(jsonElementToString(serverElement));
            }
        }

        if (dataMap.has("log")) {
            JsonObject logData = dataMap.getAsJsonObject("log");
            book.setLogData(gson.toJson(logData));
            if (logData.has("role_name")) {
                book.setRoleName(logData.get("role_name").getAsString());
            }
            if (logData.has("role_id")) {
                book.setRoleId(logData.get("role_id").getAsString());
            }
            if (logData.has("liked")) {
                book.setLikes(jsonElementToInt(logData.get("liked")));
            }
            if (logData.has("visited")) {
                book.setVisitors(jsonElementToInt(logData.get("visited")));
            }
            if (logData.has("alliance_id")) {
                book.setAllianceId(jsonElementToInt(logData.get("alliance_id")));
            }
            if (logData.has("server")) {
                book.setServerNumber(jsonElementToInt(logData.get("server")));
            }
        }

        if (dataMap.has("personal")) {
            JsonArray personal = dataMap.getAsJsonArray("personal");
            book.setPersonalData(gson.toJson(personal));
            if (personal.size() > 14) {
                book.setPower(jsonElementToInt(personal.get(14)));
            }
            if (personal.size() > 41) {
                book.setMainCityPos(jsonElementToInt(personal.get(41)));
            }
        }

        if (dataMap.has("union")) {
            JsonArray union = dataMap.getAsJsonArray("union");
            book.setUnionData(gson.toJson(union));
            if (union.size() > 0 && book.getAllianceId() == null) {
                book.setAllianceId(jsonElementToInt(union.get(0)));
            }
            if (union.size() > 3) {
                book.setAllianceName(jsonElementToString(union.get(3)));
            }
            if (union.size() > 4) {
                book.setGroupName(jsonElementToString(union.get(4)));
            }
        }

        if (dataMap.has("history")) {
            JsonArray history = dataMap.getAsJsonArray("history");
            book.setHistoryData(gson.toJson(history));
            // history 数组与游戏「展示内容设置」对应关系:
            // [0]登录天数 [1]最高赛季灭敌 [2]历史最高武勋 [3]历史最高势力值 [4]赛季参与数 [5]最高赛季攻城数
            // [6][0/1/2]最高赛季灭敌队伍(杀敌数/武将名/武将ID) [7]最高赛季拆除值 [8]永久点亮名胜数 [9]成就完成次数
            if (history.size() > 0) book.setLoginDays(jsonElementToInt(history.get(0)));
            if (history.size() > 1) book.setMaxSeasonKills(jsonElementToLong(history.get(1)));
            if (history.size() > 2) book.setMaxMeritHistory(jsonElementToLong(history.get(2)));
            if (history.size() > 3) book.setMaxPowerHistory(jsonElementToLong(history.get(3)));
            if (history.size() > 4) book.setSeasonCount(jsonElementToInt(history.get(4)));
            if (history.size() > 5) book.setMaxSeasonSiege(jsonElementToInt(history.get(5)));
            if (history.size() > 6 && history.get(6).isJsonArray()) {
                JsonArray team = history.get(6).getAsJsonArray();
                if (team.size() > 0) book.setMaxSeasonTeamKills(jsonElementToLong(team.get(0)));
                if (team.size() > 1) book.setBestTeamHeroName(jsonElementToString(team.get(1)));
                if (team.size() > 2) book.setBestTeamHeroId(jsonElementToLong(team.get(2)));
            }
            if (history.size() > 7) book.setMaxSeasonDemolish(jsonElementToInt(history.get(7)));
            if (history.size() > 8) book.setLandmarkCount(jsonElementToInt(history.get(8)));
            if (history.size() > 9) book.setAchievementCount(jsonElementToInt(history.get(9)));
        }

        if (dataMap.has("zanAndvistor")) {
            JsonArray zv = dataMap.getAsJsonArray("zanAndvistor");
            if (book.getLikes() == null && !zv.isEmpty()) {
                book.setLikes(jsonElementToInt(zv.get(0)));
            }
            if (book.getVisitors() == null && zv.size() > 1) {
                book.setVisitors(jsonElementToInt(zv.get(1)));
            }
        }

        if (dataMap.has("city_card")) {
            JsonArray cc = dataMap.getAsJsonArray("city_card");
            if (!cc.isEmpty()) {
                String ccStr = jsonElementToString(cc.get(0));
                if (!ccStr.isEmpty()) {
                    try {
                        JsonArray ccArr = gson.fromJson(ccStr, JsonArray.class);
                        if (!ccArr.isEmpty()) book.setIpAddr(jsonElementToString(ccArr.get(0)));
                        if (ccArr.size() > 2) book.setLocation(jsonElementToString(ccArr.get(2)));
                    } catch (Exception ignored) {
                    }
                }
            }
        }

        JsonObject extra = new JsonObject();
        for (String key : dataMap.keySet()) {
            if (!isKnownBookKey(key)) {
                extra.add(key, dataMap.get(key));
            }
        }
        if (!extra.isEmpty()) {
            book.setExtraData(gson.toJson(extra));
        }
        if (extra.has("popularity")) {
            book.setPopularity(jsonElementToString(extra.get("popularity")));
        }
        if (extra.has("fashion")) {
            book.setFashion(jsonElementToString(extra.get("fashion")));
        }
        if (extra.has("history_choice")) {
            book.setHistoryChoice(jsonElementToString(extra.get("history_choice")));
        }

        return book;
    }

    private static boolean isKnownBookKey(String key) {
        return switch (key) {
            case "server", "log", "personal", "union", "history", "zanAndvistor", "city_card", "area_rank_title" -> true;
            default -> false;
        };
    }

    private static String jsonElementToString(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (element.isJsonPrimitive()) {
            return element.getAsString();
        }
        return element.toString();
    }

    private static Integer jsonElementToInt(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
            return element.getAsInt();
        }
        try {
            return Integer.parseInt(element.getAsString());
        } catch (Exception e) {
            return null;
        }
    }

    private static Long jsonElementToLong(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
            return element.getAsLong();
        }
        try {
            return Long.parseLong(element.getAsString());
        } catch (Exception e) {
            return null;
        }
    }

    public static Map<String, Object> parseBookData(byte[] data) {
        try {
            JsonObject dataMap = extractBookDataObject(data);
            if (dataMap == null) {
                return null;
            }

            Map<String, Object> result = new HashMap<>();

            if (dataMap.has("log")) {
                JsonObject logData = dataMap.getAsJsonObject("log");
                if (logData.has("role_name")) {
                    result.put("role_name", logData.get("role_name").getAsString());
                }
                if (logData.has("liked")) {
                    result.put("likes", logData.get("liked").getAsInt());
                }
            }

            if (dataMap.has("server")) {
                JsonArray server = dataMap.getAsJsonArray("server");
                if (server.size() > 0) {
                    result.put("server", server.get(0).getAsString());
                }
            }

            if (dataMap.has("personal")) {
                JsonArray personal = dataMap.getAsJsonArray("personal");
                if (personal.size() > 14) {
                    result.put("power", personal.get(14).getAsInt());
                }
                if (personal.size() > 41) {
                    result.put("main_city_pos", personal.get(41).getAsInt());
                }
            }

            if (dataMap.has("union")) {
                JsonArray union = dataMap.getAsJsonArray("union");
                if (union.size() > 3) {
                    result.put("alliance_name", union.get(3).getAsString());
                }
                if (union.size() > 4) {
                    result.put("group_name", union.get(4).getAsString());
                }
            }

            if (dataMap.has("history")) {
                JsonArray history = dataMap.getAsJsonArray("history");
                if (history.size() > 0) result.put("login_days", history.get(0).getAsInt());
                if (history.size() > 1) result.put("max_season_kills", history.get(1).getAsLong());
                if (history.size() > 2) result.put("max_merit_history", history.get(2).getAsLong());
                if (history.size() > 3) result.put("max_power_history", history.get(3).getAsLong());
                if (history.size() > 4) result.put("season_count", history.get(4).getAsInt());
                if (history.size() > 5) result.put("max_season_siege", history.get(5).getAsInt());
                if (history.size() > 6 && history.get(6).isJsonArray()) {
                    JsonArray team = history.get(6).getAsJsonArray();
                    if (team.size() > 0) result.put("max_season_team_kills", team.get(0).getAsLong());
                    if (team.size() > 1) result.put("best_team_hero_name", team.get(1).getAsString());
                    if (team.size() > 2) result.put("best_team_hero_id", team.get(2).getAsLong());
                }
                if (history.size() > 7) result.put("max_season_demolish", history.get(7).getAsInt());
                if (history.size() > 8) result.put("landmark_count", history.get(8).getAsInt());
                if (history.size() > 9) result.put("achievement_count", history.get(9).getAsInt());
            }

            if (dataMap.has("zanAndvistor")) {
                JsonArray zv = dataMap.getAsJsonArray("zanAndvistor");
                if (zv.size() > 0) {
                    result.put("visitors", zv.get(0).getAsInt());
                }
            }

            if (dataMap.has("city_card")) {
                JsonArray cc = dataMap.getAsJsonArray("city_card");
                if (cc.size() > 0) {
                    String ccStr = cc.get(0).getAsString();
                    if (!ccStr.isEmpty()) {
                        JsonArray ccArr = gson.fromJson(ccStr, JsonArray.class);
                        if (ccArr.size() > 0) result.put("ip", ccArr.get(0).getAsString());
                        if (ccArr.size() > 2) result.put("location", ccArr.get(2).getAsString());
                    }
                }
            }

            result.put("raw", dataMap);
            return result;
        } catch (Exception e) {
            logger.write("解析主公簿数据失败: " + e.getMessage());
            return null;
        }
    }

    public static BattleReport parseHeroInfo(BattleReport report) {
        String[] attackAdvance = report.getAttackAdvance() != null ? report.getAttackAdvance().split(";") : new String[0];
        long attackTotal = 0;
        for (int i = 0; i < attackAdvance.length; i++) {
            if (i == 0) continue;
            String[] parts = attackAdvance[i].split(",");
            if (parts.length > 0) {
                try {
                    long star = Long.parseLong(parts[0]);
                    switch (i) {
                        case 1: report.setAttackHero1Star(star); break;
                        case 2: report.setAttackHero2Star(star); break;
                        case 3: report.setAttackHero3Star(star); break;
                    }
                    attackTotal += star;
                } catch (NumberFormatException ignored) {}
            }
        }
        report.setAttackTotalStar(attackTotal);

        String[] defendAdvance = report.getDefendAdvance() != null ? report.getDefendAdvance().split(";") : new String[0];
        long defendTotal = 0;
        for (int i = 0; i < defendAdvance.length; i++) {
            if (i == 3) continue;
            String[] parts = defendAdvance[i].split(",");
            if (parts.length > 0) {
                try {
                    long star = Long.parseLong(parts[0]);
                    switch (i) {
                        case 0: report.setDefendHero3Star(star); break;
                        case 1: report.setDefendHero2Star(star); break;
                        case 2: report.setDefendHero1Star(star); break;
                    }
                    defendTotal += star;
                } catch (NumberFormatException ignored) {}
            }
        }
        report.setDefendTotalStar(defendTotal);

        String[] attackHeroInfo = report.getAttackAllHeroInfo() != null ? report.getAttackAllHeroInfo().split(";") : new String[0];
        for (int i = 0; i < attackHeroInfo.length && i < 3; i++) {
            String[] parts = attackHeroInfo[i].split(",");
            if (parts.length >= 2) {
                try {
                    long heroId = Long.parseLong(parts[0]);
                    long heroLevel = Long.parseLong(parts[1]);
                    switch (i) {
                        case 0: report.setAttackHero1Id(heroId); report.setAttackHero1Level(heroLevel); break;
                        case 1: report.setAttackHero2Id(heroId); report.setAttackHero2Level(heroLevel); break;
                        case 2: report.setAttackHero3Id(heroId); report.setAttackHero3Level(heroLevel); break;
                    }
                } catch (NumberFormatException ignored) {}
            }
        }

        String[] defendHeroInfo = report.getDefendAllHeroInfo() != null ? report.getDefendAllHeroInfo().split(";") : new String[0];
        for (int i = 0; i < defendHeroInfo.length && i < 3; i++) {
            String[] parts = defendHeroInfo[i].split(",");
            if (parts.length >= 2) {
                try {
                    long heroId = Long.parseLong(parts[0]);
                    long heroLevel = Long.parseLong(parts[1]);
                    switch (i) {
                        case 0: report.setDefendHero1Id(heroId); report.setDefendHero1Level(heroLevel); break;
                        case 1: report.setDefendHero2Id(heroId); report.setDefendHero2Level(heroLevel); break;
                        case 2: report.setDefendHero3Id(heroId); report.setDefendHero3Level(heroLevel); break;
                    }
                } catch (NumberFormatException ignored) {}
            }
        }

        return report;
    }
}