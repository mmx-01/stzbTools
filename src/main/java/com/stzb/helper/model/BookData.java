package com.stzb.helper.model;

import jakarta.persistence.*;

@Entity
@Table(name = "book_data")
public class BookData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "role_name")
    private String roleName;

    @Column(name = "role_id")
    private String roleId;

    @Column(name = "server")
    private String server;

    @Column(name = "server_number")
    private Integer serverNumber;

    @Column(name = "server_info", columnDefinition = "TEXT")
    private String serverInfo;

    @Column(name = "server_region")
    private Integer serverRegion;

    @Column(name = "server_season_type")
    private Integer serverSeasonType;

    @Column(name = "area_rank_title")
    private String areaRankTitle;

    @Column(name = "likes")
    private Integer likes;

    @Column(name = "visitors")
    private Integer visitors;

    @Column(name = "alliance_id")
    private Integer allianceId;

    @Column(name = "power")
    private Integer power;

    @Column(name = "main_city_pos")
    private Integer mainCityPos;

    @Column(name = "alliance_name")
    private String allianceName;

    @Column(name = "group_name")
    private String groupName;

    /** history[0] 登录天数 */
    @Column(name = "login_days")
    private Integer loginDays;

    /** history[1] 最高赛季灭敌 */
    @Column(name = "max_season_kills")
    private Long maxSeasonKills;

    /** history[2] 历史最高武勋 */
    @Column(name = "max_merit_history")
    private Long maxMeritHistory;

    /** history[3] 历史最高势力值 */
    @Column(name = "max_power_history")
    private Long maxPowerHistory;

    /** history[4] 赛季参与数 */
    @Column(name = "season_count")
    private Integer seasonCount;

    /** history[5] 最高赛季攻城数 */
    @Column(name = "max_season_siege")
    private Integer maxSeasonSiege;

    /** history[6][0] 最高赛季灭敌队伍(杀敌数) */
    @Column(name = "max_season_team_kills")
    private Long maxSeasonTeamKills;

    /** history[6][1] 最高赛季灭敌队伍武将名 */
    @Column(name = "best_team_hero_name")
    private String bestTeamHeroName;

    /** history[6][2] 最高赛季灭敌队伍武将ID */
    @Column(name = "best_team_hero_id")
    private Long bestTeamHeroId;

    /** history[7] 最高赛季拆除值 */
    @Column(name = "max_season_demolish")
    private Integer maxSeasonDemolish;

    /** history[8] 永久点亮名胜数 */
    @Column(name = "landmark_count")
    private Integer landmarkCount;

    /** history[9] 成就完成次数 */
    @Column(name = "achievement_count")
    private Integer achievementCount;

    @Column(name = "ip_addr")
    private String ipAddr;

    @Column(name = "location")
    private String location;

    @Column(name = "popularity")
    private String popularity;

    @Column(name = "fashion")
    private String fashion;

    @Column(name = "history_choice")
    private String historyChoice;

    @Column(name = "log_data", columnDefinition = "TEXT")
    private String logData;

    @Column(name = "personal_data", columnDefinition = "TEXT")
    private String personalData;

    @Column(name = "union_data", columnDefinition = "TEXT")
    private String unionData;

    @Column(name = "history_data", columnDefinition = "TEXT")
    private String historyData;

    @Column(name = "extra_data", columnDefinition = "TEXT")
    private String extraData;

    @Column(name = "raw_json", columnDefinition = "LONGTEXT")
    private String rawJson;

    @Column(name = "game_server_ip")
    private String gameServerIp;

    @Column(name = "local_ip")
    private String localIp;

    @Column(name = "captured_at")
    private Long capturedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }
    public String getRoleId() { return roleId; }
    public void setRoleId(String roleId) { this.roleId = roleId; }
    public String getServer() { return server; }
    public void setServer(String server) { this.server = server; }
    public Integer getServerNumber() { return serverNumber; }
    public void setServerNumber(Integer serverNumber) { this.serverNumber = serverNumber; }
    public String getServerInfo() { return serverInfo; }
    public void setServerInfo(String serverInfo) { this.serverInfo = serverInfo; }
    public Integer getServerRegion() { return serverRegion; }
    public void setServerRegion(Integer serverRegion) { this.serverRegion = serverRegion; }
    public Integer getServerSeasonType() { return serverSeasonType; }
    public void setServerSeasonType(Integer serverSeasonType) { this.serverSeasonType = serverSeasonType; }
    public String getAreaRankTitle() { return areaRankTitle; }
    public void setAreaRankTitle(String areaRankTitle) { this.areaRankTitle = areaRankTitle; }
    public Integer getLikes() { return likes; }
    public void setLikes(Integer likes) { this.likes = likes; }
    public Integer getVisitors() { return visitors; }
    public void setVisitors(Integer visitors) { this.visitors = visitors; }
    public Integer getAllianceId() { return allianceId; }
    public void setAllianceId(Integer allianceId) { this.allianceId = allianceId; }
    public Integer getPower() { return power; }
    public void setPower(Integer power) { this.power = power; }
    public Integer getMainCityPos() { return mainCityPos; }
    public void setMainCityPos(Integer mainCityPos) { this.mainCityPos = mainCityPos; }
    public String getAllianceName() { return allianceName; }
    public void setAllianceName(String allianceName) { this.allianceName = allianceName; }
    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }
    public Integer getLoginDays() { return loginDays; }
    public void setLoginDays(Integer loginDays) { this.loginDays = loginDays; }
    public Long getMaxSeasonKills() { return maxSeasonKills; }
    public void setMaxSeasonKills(Long maxSeasonKills) { this.maxSeasonKills = maxSeasonKills; }
    public Long getMaxMeritHistory() { return maxMeritHistory; }
    public void setMaxMeritHistory(Long maxMeritHistory) { this.maxMeritHistory = maxMeritHistory; }
    public Long getMaxPowerHistory() { return maxPowerHistory; }
    public void setMaxPowerHistory(Long maxPowerHistory) { this.maxPowerHistory = maxPowerHistory; }
    public Integer getSeasonCount() { return seasonCount; }
    public void setSeasonCount(Integer seasonCount) { this.seasonCount = seasonCount; }
    public Integer getMaxSeasonSiege() { return maxSeasonSiege; }
    public void setMaxSeasonSiege(Integer maxSeasonSiege) { this.maxSeasonSiege = maxSeasonSiege; }
    public Long getMaxSeasonTeamKills() { return maxSeasonTeamKills; }
    public void setMaxSeasonTeamKills(Long maxSeasonTeamKills) { this.maxSeasonTeamKills = maxSeasonTeamKills; }
    public String getBestTeamHeroName() { return bestTeamHeroName; }
    public void setBestTeamHeroName(String bestTeamHeroName) { this.bestTeamHeroName = bestTeamHeroName; }
    public Long getBestTeamHeroId() { return bestTeamHeroId; }
    public void setBestTeamHeroId(Long bestTeamHeroId) { this.bestTeamHeroId = bestTeamHeroId; }
    public Integer getMaxSeasonDemolish() { return maxSeasonDemolish; }
    public void setMaxSeasonDemolish(Integer maxSeasonDemolish) { this.maxSeasonDemolish = maxSeasonDemolish; }
    public Integer getLandmarkCount() { return landmarkCount; }
    public void setLandmarkCount(Integer landmarkCount) { this.landmarkCount = landmarkCount; }
    public Integer getAchievementCount() { return achievementCount; }
    public void setAchievementCount(Integer achievementCount) { this.achievementCount = achievementCount; }
    public String getIpAddr() { return ipAddr; }
    public void setIpAddr(String ipAddr) { this.ipAddr = ipAddr; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getPopularity() { return popularity; }
    public void setPopularity(String popularity) { this.popularity = popularity; }
    public String getFashion() { return fashion; }
    public void setFashion(String fashion) { this.fashion = fashion; }
    public String getHistoryChoice() { return historyChoice; }
    public void setHistoryChoice(String historyChoice) { this.historyChoice = historyChoice; }
    public String getLogData() { return logData; }
    public void setLogData(String logData) { this.logData = logData; }
    public String getPersonalData() { return personalData; }
    public void setPersonalData(String personalData) { this.personalData = personalData; }
    public String getUnionData() { return unionData; }
    public void setUnionData(String unionData) { this.unionData = unionData; }
    public String getHistoryData() { return historyData; }
    public void setHistoryData(String historyData) { this.historyData = historyData; }
    public String getExtraData() { return extraData; }
    public void setExtraData(String extraData) { this.extraData = extraData; }
    public String getRawJson() { return rawJson; }
    public void setRawJson(String rawJson) { this.rawJson = rawJson; }
    public String getGameServerIp() { return gameServerIp; }
    public void setGameServerIp(String gameServerIp) { this.gameServerIp = gameServerIp; }
    public String getLocalIp() { return localIp; }
    public void setLocalIp(String localIp) { this.localIp = localIp; }
    public Long getCapturedAt() { return capturedAt; }
    public void setCapturedAt(Long capturedAt) { this.capturedAt = capturedAt; }
}
