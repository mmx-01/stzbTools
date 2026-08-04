-- 《率土之滨》宝物库表结构
-- 数据来源: https://stzb.163.com/json/gear_id.json?gameid=g10
DROP TABLE IF EXISTS `stzb_gears`;
CREATE TABLE `stzb_gears` (
  `id` INT NOT NULL COMMENT '宝物唯一ID',
  `name` VARCHAR(64) NOT NULL COMMENT '宝物名称',
  `type` VARCHAR(32) DEFAULT NULL COMMENT '宝物类型(武器/防具等)',
  `quality` VARCHAR(16) DEFAULT NULL COMMENT '品质(稀世/稀有等)',
  `skillName` VARCHAR(128) DEFAULT NULL COMMENT '特技名称',
  `skillDesc` TEXT COMMENT '特技效果描述',
  `desc` TEXT COMMENT '宝物背景描述',
  `obtain` VARCHAR(256) DEFAULT NULL COMMENT '获取方式',
  `condition` VARCHAR(128) DEFAULT NULL COMMENT '使用/装备条件',
  `featureGroup` TINYINT DEFAULT NULL COMMENT '特性分组ID',
  `woodForge` TINYINT DEFAULT NULL COMMENT '木质锻造等级',
  `ironForge` TINYINT DEFAULT NULL COMMENT '铁质锻造等级',
  `woodAdvance` TINYINT DEFAULT NULL COMMENT '木质进阶等级',
  `ironAdvance` TINYINT DEFAULT NULL COMMENT '铁质进阶等级',
  `woodEnchant` VARCHAR(8) DEFAULT NULL COMMENT '可否木质附魔(yes/no)',
  `ironEnchant` VARCHAR(8) DEFAULT NULL COMMENT '可否铁质附魔(yes/no)',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='率土之滨宝物库';
