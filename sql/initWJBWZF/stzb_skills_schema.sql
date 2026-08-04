-- 《率土之滨》战法库表结构
-- 数据来源: https://stzb.163.com/json/skill_extra.json?gameid=g10
DROP TABLE IF EXISTS `stzb_skills`;
CREATE TABLE `stzb_skills` (
  `id` INT NOT NULL COMMENT '战法唯一ID',
  `name` VARCHAR(64) NOT NULL COMMENT '战法名称',
  `type` VARCHAR(16) DEFAULT NULL COMMENT '战法类型(主动/被动/指挥/追击)',
  `soldierType` VARCHAR(32) DEFAULT NULL COMMENT '适用兵种',
  `targetType` VARCHAR(64) DEFAULT NULL COMMENT '目标类型',
  `targetShow` VARCHAR(64) DEFAULT NULL COMMENT '目标展示',
  `desc` TEXT COMMENT '满级效果描述',
  `desc_level1` TEXT COMMENT '1级效果描述',
  `distance` TINYINT DEFAULT NULL COMMENT '有效距离',
  `effect` VARCHAR(64) DEFAULT NULL COMMENT '效果分类',
  `zfQuality` VARCHAR(8) DEFAULT NULL COMMENT '战法品质(S/A/B/C/D)',
  `probability` VARCHAR(32) DEFAULT NULL COMMENT '发动概率',
  `isAppear` VARCHAR(8) DEFAULT NULL COMMENT '是否显示',
  `skillCount` TINYINT DEFAULT NULL COMMENT '技能段数',
  `studyDesc` TEXT COMMENT '学习/拆解说明',
  `studyDesc2` TEXT COMMENT '研究进度加成说明',
  `studyStar` TINYINT DEFAULT NULL COMMENT '学习所需星级',
  `notice` VARCHAR(256) DEFAULT NULL COMMENT '备注',
  `dismantling` TEXT COMMENT '拆解来源汇总',
  `disassembleHero1` VARCHAR(128) DEFAULT NULL COMMENT '拆解来源武将1',
  `disassembleHero2` VARCHAR(128) DEFAULT NULL COMMENT '拆解来源武将2',
  `disassembleHero3` VARCHAR(128) DEFAULT NULL COMMENT '拆解来源武将3',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='率土之滨战法库';
