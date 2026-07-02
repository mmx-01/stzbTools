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
        public static int neededReportPos = 0;
        public static boolean needGetReport = false;
        public static boolean needSyncTeamUser = false;
        public static boolean bindIpInfo = false;
        public static boolean needGetBattleData = false;
        public static boolean needPushBookData = false;
        public static boolean needPushBattleCallData = false;
    }
}