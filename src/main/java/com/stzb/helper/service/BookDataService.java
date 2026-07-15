package com.stzb.helper.service;

import com.stzb.helper.global.LogWriter;
import com.stzb.helper.model.BookData;
import com.stzb.helper.model.BookDataRepository;
import com.stzb.helper.parse.DataParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookDataService {

    private static final LogWriter logger = LogWriter.getInstance();

    @Autowired
    private BookDataRepository bookDataRepository;

    @Autowired
    private HeroDictionaryService heroDictionaryService;

    @Transactional
    public BookData saveAndPrint(byte[] data, String gameServerIp, String localIp) {
        BookData book = DataParser.buildBookData(data, gameServerIp, localIp);
        if (book == null) {
            logger.write("主公簿数据构建失败，无法保存");
            return null;
        }

        printBookData(book);
        BookData saved = bookDataRepository.save(book);
        if (saved.getBestTeamHeroId() != null && saved.getBestTeamHeroName() != null) {
            heroDictionaryService.learnFromBookData(saved.getBestTeamHeroId(), saved.getBestTeamHeroName());
        }
        logger.write("主公簿数据已保存到 MySQL 表 book_data, id=" + saved.getId() + " (数据库: stzb)");
        return saved;
    }

    private void printBookData(BookData b) {
        logger.write("========== 主公簿数据 ==========");
        logger.write("【角色】角色名=" + nv(b.getRoleName()) + " | 角色ID=" + nv(b.getRoleId()));
        logger.write("【区服】代号=" + nv(b.getServer()) + " | 编号=" + nv(b.getServerNumber())
                + " | 区域码=" + nv(b.getServerRegion()) + " | 赛季类型=" + nv(b.getServerSeasonType()));
        logger.write("【角色】全区称号=" + nv(b.getAreaRankTitle()) + " | 点赞=" + nv(b.getLikes())
                + " | 访客=" + nv(b.getVisitors()) + " | 当前势力=" + nv(b.getPower())
                + " | 主城坐标=" + nv(b.getMainCityPos()));
        logger.write("【同盟】同盟ID=" + nv(b.getAllianceId()) + " | 同盟名=" + nv(b.getAllianceName())
                + " | 分组=" + nv(b.getGroupName()));
        logger.write("【历史】登录天数=" + nv(b.getLoginDays()) + " | 最高赛季灭敌=" + nv(b.getMaxSeasonKills())
                + " | 历史最高武勋=" + nv(b.getMaxMeritHistory()) + " | 历史最高势力值=" + nv(b.getMaxPowerHistory()));
        logger.write("【历史】赛季参与数=" + nv(b.getSeasonCount()) + " | 最高赛季攻城数=" + nv(b.getMaxSeasonSiege())
                + " | 最高赛季拆除值=" + nv(b.getMaxSeasonDemolish()));
        logger.write("【历史】最高赛季灭敌队伍=" + nv(b.getMaxSeasonTeamKills()) + " | 武将=" + nv(b.getBestTeamHeroName())
                + " | 武将ID=" + nv(b.getBestTeamHeroId()));
        logger.write("【历史】永久点亮名胜数=" + nv(b.getLandmarkCount()) + " | 成就完成次数=" + nv(b.getAchievementCount()));
        logger.write("【扩展】人气=" + nv(b.getPopularity()) + " | 时装=" + nv(b.getFashion())
                + " | 展示项=" + nv(b.getHistoryChoice()));
        logger.write("【归属】IP=" + nv(b.getIpAddr()) + " | 归属地=" + nv(b.getLocation()));
        logger.write("【网络】游戏服务器=" + nv(b.getGameServerIp()) + " | 本地=" + nv(b.getLocalIp()));
        logger.write("【history JSON】" + truncate(b.getHistoryData(), 300));
        logger.write("================================");
    }

    private static String nv(Object v) {
        return v == null ? "-" : String.valueOf(v);
    }

    private static String truncate(String s, int max) {
        if (s == null || s.isEmpty()) {
            return "-";
        }
        return s.length() > max ? s.substring(0, max) + "..." : s;
    }
}
