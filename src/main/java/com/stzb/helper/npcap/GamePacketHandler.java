package com.stzb.helper.npcap;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.stzb.helper.global.GlobalVariables;
import com.stzb.helper.global.LogWriter;
import com.stzb.helper.model.*;
import com.stzb.helper.parse.DataParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;

@Component
public class GamePacketHandler {

    private static final LogWriter logger = LogWriter.getInstance();
    private static final Gson gson = new Gson();

    @Autowired
    private com.stzb.helper.service.TeamUserService teamUserService;

    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private BattleReportRepository battleReportRepository;

    @Autowired
    private com.stzb.helper.service.BookDataService bookDataService;

    @Autowired
    private com.stzb.helper.service.ProtocolDiscoveryService protocolDiscoveryService;

    private boolean databaseSelected = false;

    public static boolean isValidGamePacketStructure(byte[] buf) {
        if (buf == null || buf.length < 17) {
            return false;
        }
        java.nio.ByteBuffer buffer = java.nio.ByteBuffer.wrap(buf);
        int bufsize = buffer.getInt(0);
        if (buf[12] != 3 && buf[12] != 5) {
            return false;
        }
        return bufsize > 0 && bufsize <= buf.length + 1024;
    }

    /** @deprecated use {@link #isValidGamePacketStructure(byte[])} for capture; kept for proxy filter */
    public static boolean isLikelyGamePacket(byte[] buf) {
        if (!isValidGamePacketStructure(buf)) {
            return false;
        }
        java.nio.ByteBuffer buffer = java.nio.ByteBuffer.wrap(buf);
        int cmdId = buffer.getInt(4);
        return cmdId == 103 || cmdId == 92 || cmdId == 3686;
    }

    public void handleRawBuffer(byte[] buf, String srcIP, String dstIP, ExecutorService executorService) {
        if (!isValidGamePacketStructure(buf)) {
            return;
        }

        ByteBuffer buffer = java.nio.ByteBuffer.wrap(buf);
        int cmdId = buffer.getInt(4);

        if (cmdId == 103 || cmdId == 92) {
            byte[] data = java.util.Arrays.copyOfRange(buf, 17, buf.length);
            handlePacket(cmdId, data, srcIP, dstIP, executorService);
            return;
        }

        if (cmdId == 3686) {
            byte type = buf[12];
            byte[] data = DataParser.decodeBookPayload(buf);
            if (data.length == 0) {
                logger.write("主公簿协议3686解密失败, 数据类型=" + type);
                return;
            }
            handleBookData(data, srcIP, dstIP, executorService);
            return;
        }

        executorService.submit(() -> protocolDiscoveryService.capture(cmdId, buf, srcIP, dstIP));
    }

    public void handlePacket(int cmdId, byte[] data, String srcIP, String dstIP, ExecutorService executorService) {
        logger.write("检测到游戏协议: cmdId=" + cmdId + ", 数据长度=" + data.length
                + (srcIP.isEmpty() ? "" : ", src=" + srcIP + ", dst=" + dstIP));

        if (cmdId == 103) {
            executorService.submit(() -> parseTeamUser(data));
        } else if (cmdId == 92) {
            executorService.submit(() -> {
                if (GlobalVariables.WebExVar.needGetBattleData) {
                    logger.write("已开启获取详细战报,目前会暂停考勤战报的获取");
                    parseBattleData(data);
                } else {
                    parseReport(data);
                }
            });
        }
    }

    private void handleBookData(byte[] data, String srcIP, String dstIP, ExecutorService executorService) {
        logger.write("检测到主公簿协议(3686), 解压后长度=" + data.length + ", 内容开头=" + previewText(data, 80));

        DataParser.BookBindInfo bindInfo = DataParser.extractBookBindInfo(data);
        if (bindInfo == null) {
            logger.write("主公簿JSON解析失败，内容预览: " + previewText(data, 120));
            return;
        }

        String gameServerIp = srcIP;
        String localIp = dstIP;
        executorService.submit(() -> bookDataService.saveAndPrint(data, gameServerIp, localIp));

        if (!databaseSelected) {
            if (!srcIP.isEmpty()) {
                logger.write("本地IP：" + dstIP);
                logger.write("游戏服务器IP：" + srcIP);
                GlobalVariables.onlySrcIp = srcIP;
                GlobalVariables.onlyDstIp = dstIP;
            }
            logger.write("收到主公簿数据: " + bindInfo.getRoleName() + "@" + bindInfo.getServer());
            databaseSelected = true;
        }
    }

    private void parseTeamUser(byte[] data) {
        logger.write("收到同盟成员消息");
        byte[] msgdata = DataParser.parseZlibData(data);
        if (msgdata.length > 0) {
            try {
                String jsonStr = new String(msgdata);
                JsonArray jsondata = gson.fromJson(jsonStr, JsonArray.class);

                List<TeamUser> teamUsers = new ArrayList<>();
                List<Integer> ids = new ArrayList<>();
                for (JsonElement item : jsondata) {
                    JsonArray arr = item.getAsJsonArray();
                    Object[] arrObj = new Object[arr.size()];
                    for (int i = 0; i < arr.size(); i++) {
                        JsonElement elem = arr.get(i);
                        if (elem.isJsonPrimitive()) {
                            if (elem.getAsJsonPrimitive().isNumber()) {
                                arrObj[i] = elem.getAsDouble();
                            } else {
                                arrObj[i] = elem.getAsString();
                            }
                        } else {
                            arrObj[i] = elem.toString();
                        }
                    }
                    TeamUser user = TeamUser.fromJsonArray(arrObj);
                    teamUsers.add(user);
                    ids.add(user.getId());
                }

                logger.write("同盟成员消息解析成功！共" + teamUsers.size() + "人");
                teamUserService.syncTeamUsers(teamUsers, ids);
            } catch (Exception e) {
                logger.write("解析同盟成员消息失败: " + e.getMessage());
            }
        } else {
            logger.write("解析同盟成员消息失败");
        }
    }

    private void parseReport(byte[] data) {
        logger.write("收到同盟战报消息");
        if (!GlobalVariables.WebExVar.needGetReport) {
            logger.write("由于未开启获取战报,本次跳过解析");
            return;
        }

        byte[] msgdata = DataParser.parseZlibData(data);
        if (msgdata.length > 0) {
            try {
                String jsonStr = new String(msgdata);
                JsonArray jsondata = gson.fromJson(jsonStr, JsonArray.class);

                List<Report> reports = new ArrayList<>();
                List<Report> neededReports = new ArrayList<>();

                for (JsonElement v : jsondata) {
                    JsonArray arr = v.getAsJsonArray();
                    if (arr.size() > 0) {
                        Report report = gson.fromJson(arr.get(0), Report.class);
                        reports.add(report);
                        if (report.getWid() != null && report.getWid().equals(GlobalVariables.WebExVar.neededReportPos)) {
                            neededReports.add(report);
                        }
                    }
                }

                logger.write("解析同盟战报成功,共" + reports.size() + "条 符合条件的共" + neededReports.size() + "条");
                if (!neededReports.isEmpty()) {
                    reportRepository.saveAll(neededReports);
                }
            } catch (Exception e) {
                logger.write("解析同盟战报消息失败: " + e.getMessage());
            }
        } else {
            logger.write("解析同盟战报消息失败");
        }
    }

    private void parseBattleData(byte[] data) {
        byte[] msgdata = DataParser.parseZlibData(data);
        if (msgdata.length > 0) {
            try {
                String jsonStr = new String(msgdata);
                JsonArray rawData = gson.fromJson(jsonStr, JsonArray.class);

                int battleCount = 0;
                for (JsonElement item : rawData) {
                    JsonArray battleArray = item.getAsJsonArray();
                    if (battleArray.size() > 0) {
                        JsonObject battleMap = battleArray.get(0).getAsJsonObject();
                        BattleReport battleData = gson.fromJson(battleMap, BattleReport.class);

                        String widStr = battleData.getWid() != null ? battleData.getWid() : "";

                        BattleReport report = new BattleReport();
                        report.setBattleId(battleData.getBattleId());
                        report.setAttackHelpId(battleData.getAttackHelpId());
                        report.setTime(battleData.getTime());
                        report.setWid(widStr);
                        report.setWidName(battleData.getWidName());
                        report.setAttackName(battleData.getAttackName());
                        report.setAttackUnionName(battleData.getAttackUnionName());
                        report.setAttackClanName(battleData.getAttackClanName());
                        report.setDefendClanName(battleData.getDefendClanName());
                        report.setDefendName(battleData.getDefendName());
                        report.setDefendUnionName(battleData.getDefendUnionName());
                        report.setAttackAdvance(battleData.getAttackAdvance());
                        report.setAttackAllHeroInfo(battleData.getAttackAllHeroInfo());
                        report.setAttackerGearInfo(battleData.getAttackerGearInfo());
                        report.setDefendAdvance(battleData.getDefendAdvance());
                        report.setDefendAllHeroInfo(battleData.getDefendAllHeroInfo());
                        report.setDefenderGearInfo(battleData.getDefenderGearInfo());
                        report.setAttackHeroType(battleData.getAttackHeroType());
                        report.setAttackHeroTypeAdvance(battleData.getAttackHeroTypeAdvance());
                        report.setDefendHeroType(battleData.getDefendHeroType());
                        report.setDefendHeroTypeAdvance(battleData.getDefendHeroTypeAdvance());
                        report.setAttackHp(battleData.getAttackHp());
                        report.setDefendHp(battleData.getDefendHp());
                        report.setNpc(battleData.getNpc());
                        report.setAllSkillInfo(battleData.getAllSkillInfo());
                        report.setResult(battleData.getResult());
                        report.setAttackIdu(battleData.getAttackIdu());
                        report.setDefendIdu(battleData.getDefendIdu());

                        report = DataParser.parseHeroInfo(report);

                        BattleReport existing = battleReportRepository.findByBattleId(report.getBattleId());
                        if (existing == null) {
                            battleReportRepository.save(report);
                            battleCount++;
                        }
                    }
                }

                logger.write("共处理 " + battleCount + " 条战斗记录");
            } catch (Exception e) {
                logger.write("解析战斗数据失败: " + e.getMessage());
            }
        }
    }

    private static String previewText(byte[] data, int maxLen) {
        if (data == null || data.length == 0) {
            return "";
        }
        String text = new String(data);
        if (text.length() > maxLen) {
            return text.substring(0, maxLen) + "...";
        }
        return text;
    }
}
