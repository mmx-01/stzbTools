package com.stzb.helper.global;

public class GlobalVariables {

    public static final String VERSION = "1.0.0";
    public static final boolean IS_DEBUG = false;

    public static String onlySrcIp = "";
    public static String onlyDstIp = "";
    public static boolean packetLoss = false;
    public static byte[] lossBytes = new byte[0];
    public static int lossCmdId = 0;
    public static int needBufSize = 0;

    public static class WebExVar {
        /** 考勤战报目标坐标 wid；0 表示不过滤；当前写死只抓该坐标 */
        public static int neededReportPos = 9730895;
        /** 默认开启考勤战报抓取（启动即生效，无需再调 /api/report/enable） */
        public static boolean needGetReport = true;
        /** 暂时关闭协议发现/武将协议刷屏日志（数据仍静默缓存，可用 /api/capture 查） */
        public static boolean protocolDiscoveryLogEnabled = false;
        public static boolean needSyncTeamUser = false;
        public static boolean bindIpInfo = false;
        public static boolean needGetBattleData = false;
        public static boolean needPushBookData = false;
        public static boolean needPushBattleCallData = false;
    }
}