package com.stzb.helper.parse;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class LandProtocolParser {

    private LandProtocolParser() {
    }

    public static LandCaptureInfo parse(int cmdId, String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            JsonElement root = JsonParser.parseString(json);
            if (cmdId == 21 && root.isJsonArray()) {
                return parseFortress21(root.getAsJsonArray(), json);
            }
            if (cmdId == 949 && root.isJsonArray()) {
                return parseLand949(root.getAsJsonArray(), json);
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    /** cmdId=21: ["要塞名","归属","同盟",...,x,y,...] */
    private static LandCaptureInfo parseFortress21(JsonArray arr, String rawJson) {
        if (arr.size() < 6) {
            return null;
        }

        LandCaptureInfo info = new LandCaptureInfo();
        info.cmdId = 21;
        info.landType = "fortress";
        info.buildingName = jsonString(arr, 0);
        info.ownerName = jsonString(arr, 1);
        info.allianceName = jsonString(arr, 2);
        info.x = jsonInt(arr, 4);
        info.y = jsonInt(arr, 5);
        info.garrisonSlotUsed = jsonInt(arr, 24);
        info.roleId = findRoleId(arr);
        info.teams = extractNonEmptyArrays(arr);
        info.rawJson = rawJson;

        if (info.x != null && info.y != null) {
            info.coordKey = info.x + "," + info.y;
            info.pos = info.x * 10000 + info.y;
        }
        return info;
    }

    /** cmdId=949: [0,[wid],[[wid,...,"玩家","区域",...]]] */
    private static LandCaptureInfo parseLand949(JsonArray root, String rawJson) {
        if (root.size() < 3 || !root.get(2).isJsonArray()) {
            return null;
        }
        JsonArray blocks = root.get(2).getAsJsonArray();
        if (blocks.isEmpty() || !blocks.get(0).isJsonArray()) {
            return null;
        }
        JsonArray detail = blocks.get(0).getAsJsonArray();
        if (detail.size() < 15) {
            return null;
        }

        LandCaptureInfo info = new LandCaptureInfo();
        info.cmdId = 949;
        info.landType = guessLandType949(info.buildingName, detail);
        info.wid = jsonInt(detail, 0);
        info.pos = info.wid;
        info.coordText = jsonString(detail, 5);
        info.garrisonInfo = jsonString(detail, 10);
        info.ownerName = jsonString(detail, 13);
        info.regionName = jsonString(detail, 14);
        info.teams = new ArrayList<>();
        info.rawJson = rawJson;

        if (root.size() > 1 && root.get(1).isJsonArray() && !root.get(1).getAsJsonArray().isEmpty()) {
            Integer widFromHeader = jsonInt(root.get(1).getAsJsonArray(), 0);
            if (info.wid == null) {
                info.wid = widFromHeader;
                info.pos = widFromHeader;
            }
        }
        if (info.wid != null) {
            info.coordKey = String.valueOf(info.wid);
        }
        return info;
    }

    private static String guessLandType949(String buildingName, JsonArray detail) {
        String region = jsonString(detail, 14);
        if (region != null && !region.isEmpty()) {
            return "land";
        }
        return "land";
    }

    private static String findRoleId(JsonArray arr) {
        for (JsonElement el : arr) {
            if (el.isJsonPrimitive() && el.getAsJsonPrimitive().isString()) {
                String s = el.getAsString();
                if (s.length() >= 10 && s.matches("[a-z0-9]+")) {
                    return s;
                }
            }
        }
        return null;
    }

    private static List<Map<String, Object>> extractNonEmptyArrays(JsonArray arr) {
        List<Map<String, Object>> teams = new ArrayList<>();
        for (int i = 0; i < arr.size(); i++) {
            JsonElement el = arr.get(i);
            if (el.isJsonArray() && el.getAsJsonArray().size() > 0) {
                Map<String, Object> team = new LinkedHashMap<>();
                team.put("index", i);
                team.put("data", el.getAsJsonArray().toString());
                teams.add(team);
            }
        }
        return teams;
    }

    private static String jsonString(JsonArray arr, int index) {
        if (index >= arr.size() || !arr.get(index).isJsonPrimitive()) {
            return null;
        }
        try {
            return arr.get(index).getAsString();
        } catch (Exception e) {
            return arr.get(index).toString();
        }
    }

    private static Integer jsonInt(JsonArray arr, int index) {
        if (index >= arr.size() || !arr.get(index).isJsonPrimitive()) {
            return null;
        }
        try {
            return arr.get(index).getAsInt();
        } catch (Exception e) {
            return null;
        }
    }

    public static class LandCaptureInfo {
        public int cmdId;
        public String landType;
        public Integer wid;
        public Integer pos;
        public Integer x;
        public Integer y;
        public String coordKey;
        public String buildingName;
        public String ownerName;
        public String allianceName;
        public String regionName;
        public String coordText;
        public String garrisonInfo;
        public Integer garrisonSlotUsed;
        public String roleId;
        public List<Map<String, Object>> teams = new ArrayList<>();
        public String rawJson;
        public long capturedAt;

        public Map<String, Object> toMap(boolean includeRaw) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("cmd_id", cmdId);
            map.put("land_type", landType);
            map.put("wid", wid);
            map.put("pos", pos);
            map.put("x", x);
            map.put("y", y);
            map.put("coord_key", coordKey);
            map.put("building_name", buildingName);
            map.put("owner_name", ownerName);
            map.put("alliance_name", allianceName);
            map.put("region_name", regionName);
            map.put("coord_text", coordText);
            map.put("garrison_info", garrisonInfo);
            map.put("garrison_slot_used", garrisonSlotUsed);
            map.put("role_id", roleId);
            map.put("team_count", teams != null ? teams.size() : 0);
            map.put("teams", teams);
            map.put("captured_at", capturedAt);
            map.put("has_hero_detail", teams != null && !teams.isEmpty());
            if (includeRaw && rawJson != null) {
                map.put("raw_json", rawJson);
            }
            return map;
        }
    }
}
