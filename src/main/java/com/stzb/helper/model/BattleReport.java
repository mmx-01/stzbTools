package com.stzb.helper.model;

import jakarta.persistence.*;

@Entity
@Table(name = "battle_report")
public class BattleReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "battle_id", unique = true)
    private Long battleId;

    @Column(name = "attack_help_id")
    private String attackHelpId;

    @Column(name = "time")
    private Long time;

    @Column(name = "wid")
    private String wid;

    @Column(name = "wid_name")
    private String widName;

    @Column(name = "attack_name")
    private String attackName;

    @Column(name = "attack_union_name")
    private String attackUnionName;

    @Column(name = "attack_clan_name")
    private String attackClanName;

    @Column(name = "defend_clan_name")
    private String defendClanName;

    @Column(name = "attack_idu")
    private String attackIdu;

    @Column(name = "defend_idu")
    private String defendIdu;

    @Column(name = "defend_name")
    private String defendName;

    @Column(name = "defend_union_name")
    private String defendUnionName;

    @Column(name = "attack_advance")
    private String attackAdvance;

    @Column(name = "attack_all_hero_info")
    private String attackAllHeroInfo;

    @Column(name = "attacker_gear_info")
    private String attackerGearInfo;

    @Column(name = "defend_advance")
    private String defendAdvance;

    @Column(name = "defend_all_hero_info")
    private String defendAllHeroInfo;

    @Column(name = "defender_gear_info")
    private String defenderGearInfo;

    @Column(name = "attack_hero_type")
    private String attackHeroType;

    @Column(name = "attack_hero_type_advance")
    private String attackHeroTypeAdvance;

    @Column(name = "defend_hero_type")
    private String defendHeroType;

    @Column(name = "defend_hero_type_advance")
    private String defendHeroTypeAdvance;

    @Column(name = "attack_hero1_id")
    private Long attackHero1Id;

    @Column(name = "attack_hero2_id")
    private Long attackHero2Id;

    @Column(name = "attack_hero3_id")
    private Long attackHero3Id;

    @Column(name = "attack_hero1_level")
    private Long attackHero1Level;

    @Column(name = "attack_hero2_level")
    private Long attackHero2Level;

    @Column(name = "attack_hero3_level")
    private Long attackHero3Level;

    @Column(name = "attack_hero1_star")
    private Long attackHero1Star;

    @Column(name = "attack_hero2_star")
    private Long attackHero2Star;

    @Column(name = "attack_hero3_star")
    private Long attackHero3Star;

    @Column(name = "attack_total_star")
    private Long attackTotalStar;

    @Column(name = "defend_hero1_id")
    private Long defendHero1Id;

    @Column(name = "defend_hero2_id")
    private Long defendHero2Id;

    @Column(name = "defend_hero3_id")
    private Long defendHero3Id;

    @Column(name = "defend_hero1_level")
    private Long defendHero1Level;

    @Column(name = "defend_hero2_level")
    private Long defendHero2Level;

    @Column(name = "defend_hero3_level")
    private Long defendHero3Level;

    @Column(name = "defend_hero1_star")
    private Long defendHero1Star;

    @Column(name = "defend_hero2_star")
    private Long defendHero2Star;

    @Column(name = "defend_hero3_star")
    private Long defendHero3Star;

    @Column(name = "defend_total_star")
    private Long defendTotalStar;

    @Column(name = "attack_hp")
    private Long attackHp;

    @Column(name = "defend_hp")
    private Long defendHp;

    @Column(name = "npc")
    private Long npc;

    @Column(name = "all_skill_info")
    private String allSkillInfo;

    @Column(name = "result")
    private Long result;

    public BattleReport() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBattleId() {
        return battleId;
    }

    public void setBattleId(Long battleId) {
        this.battleId = battleId;
    }

    public String getAttackHelpId() {
        return attackHelpId;
    }

    public void setAttackHelpId(String attackHelpId) {
        this.attackHelpId = attackHelpId;
    }

    public Long getTime() {
        return time;
    }

    public void setTime(Long time) {
        this.time = time;
    }

    public String getWid() {
        return wid;
    }

    public void setWid(String wid) {
        this.wid = wid;
    }

    public String getWidName() {
        return widName;
    }

    public void setWidName(String widName) {
        this.widName = widName;
    }

    public String getAttackName() {
        return attackName;
    }

    public void setAttackName(String attackName) {
        this.attackName = attackName;
    }

    public String getAttackUnionName() {
        return attackUnionName;
    }

    public void setAttackUnionName(String attackUnionName) {
        this.attackUnionName = attackUnionName;
    }

    public String getAttackClanName() {
        return attackClanName;
    }

    public void setAttackClanName(String attackClanName) {
        this.attackClanName = attackClanName;
    }

    public String getDefendClanName() {
        return defendClanName;
    }

    public void setDefendClanName(String defendClanName) {
        this.defendClanName = defendClanName;
    }

    public String getAttackIdu() {
        return attackIdu;
    }

    public void setAttackIdu(String attackIdu) {
        this.attackIdu = attackIdu;
    }

    public String getDefendIdu() {
        return defendIdu;
    }

    public void setDefendIdu(String defendIdu) {
        this.defendIdu = defendIdu;
    }

    public String getDefendName() {
        return defendName;
    }

    public void setDefendName(String defendName) {
        this.defendName = defendName;
    }

    public String getDefendUnionName() {
        return defendUnionName;
    }

    public void setDefendUnionName(String defendUnionName) {
        this.defendUnionName = defendUnionName;
    }

    public String getAttackAdvance() {
        return attackAdvance;
    }

    public void setAttackAdvance(String attackAdvance) {
        this.attackAdvance = attackAdvance;
    }

    public String getAttackAllHeroInfo() {
        return attackAllHeroInfo;
    }

    public void setAttackAllHeroInfo(String attackAllHeroInfo) {
        this.attackAllHeroInfo = attackAllHeroInfo;
    }

    public String getAttackerGearInfo() {
        return attackerGearInfo;
    }

    public void setAttackerGearInfo(String attackerGearInfo) {
        this.attackerGearInfo = attackerGearInfo;
    }

    public String getDefendAdvance() {
        return defendAdvance;
    }

    public void setDefendAdvance(String defendAdvance) {
        this.defendAdvance = defendAdvance;
    }

    public String getDefendAllHeroInfo() {
        return defendAllHeroInfo;
    }

    public void setDefendAllHeroInfo(String defendAllHeroInfo) {
        this.defendAllHeroInfo = defendAllHeroInfo;
    }

    public String getDefenderGearInfo() {
        return defenderGearInfo;
    }

    public void setDefenderGearInfo(String defenderGearInfo) {
        this.defenderGearInfo = defenderGearInfo;
    }

    public String getAttackHeroType() {
        return attackHeroType;
    }

    public void setAttackHeroType(String attackHeroType) {
        this.attackHeroType = attackHeroType;
    }

    public String getAttackHeroTypeAdvance() {
        return attackHeroTypeAdvance;
    }

    public void setAttackHeroTypeAdvance(String attackHeroTypeAdvance) {
        this.attackHeroTypeAdvance = attackHeroTypeAdvance;
    }

    public String getDefendHeroType() {
        return defendHeroType;
    }

    public void setDefendHeroType(String defendHeroType) {
        this.defendHeroType = defendHeroType;
    }

    public String getDefendHeroTypeAdvance() {
        return defendHeroTypeAdvance;
    }

    public void setDefendHeroTypeAdvance(String defendHeroTypeAdvance) {
        this.defendHeroTypeAdvance = defendHeroTypeAdvance;
    }

    public Long getAttackHero1Id() {
        return attackHero1Id;
    }

    public void setAttackHero1Id(Long attackHero1Id) {
        this.attackHero1Id = attackHero1Id;
    }

    public Long getAttackHero2Id() {
        return attackHero2Id;
    }

    public void setAttackHero2Id(Long attackHero2Id) {
        this.attackHero2Id = attackHero2Id;
    }

    public Long getAttackHero3Id() {
        return attackHero3Id;
    }

    public void setAttackHero3Id(Long attackHero3Id) {
        this.attackHero3Id = attackHero3Id;
    }

    public Long getAttackHero1Level() {
        return attackHero1Level;
    }

    public void setAttackHero1Level(Long attackHero1Level) {
        this.attackHero1Level = attackHero1Level;
    }

    public Long getAttackHero2Level() {
        return attackHero2Level;
    }

    public void setAttackHero2Level(Long attackHero2Level) {
        this.attackHero2Level = attackHero2Level;
    }

    public Long getAttackHero3Level() {
        return attackHero3Level;
    }

    public void setAttackHero3Level(Long attackHero3Level) {
        this.attackHero3Level = attackHero3Level;
    }

    public Long getAttackHero1Star() {
        return attackHero1Star;
    }

    public void setAttackHero1Star(Long attackHero1Star) {
        this.attackHero1Star = attackHero1Star;
    }

    public Long getAttackHero2Star() {
        return attackHero2Star;
    }

    public void setAttackHero2Star(Long attackHero2Star) {
        this.attackHero2Star = attackHero2Star;
    }

    public Long getAttackHero3Star() {
        return attackHero3Star;
    }

    public void setAttackHero3Star(Long attackHero3Star) {
        this.attackHero3Star = attackHero3Star;
    }

    public Long getAttackTotalStar() {
        return attackTotalStar;
    }

    public void setAttackTotalStar(Long attackTotalStar) {
        this.attackTotalStar = attackTotalStar;
    }

    public Long getDefendHero1Id() {
        return defendHero1Id;
    }

    public void setDefendHero1Id(Long defendHero1Id) {
        this.defendHero1Id = defendHero1Id;
    }

    public Long getDefendHero2Id() {
        return defendHero2Id;
    }

    public void setDefendHero2Id(Long defendHero2Id) {
        this.defendHero2Id = defendHero2Id;
    }

    public Long getDefendHero3Id() {
        return defendHero3Id;
    }

    public void setDefendHero3Id(Long defendHero3Id) {
        this.defendHero3Id = defendHero3Id;
    }

    public Long getDefendHero1Level() {
        return defendHero1Level;
    }

    public void setDefendHero1Level(Long defendHero1Level) {
        this.defendHero1Level = defendHero1Level;
    }

    public Long getDefendHero2Level() {
        return defendHero2Level;
    }

    public void setDefendHero2Level(Long defendHero2Level) {
        this.defendHero2Level = defendHero2Level;
    }

    public Long getDefendHero3Level() {
        return defendHero3Level;
    }

    public void setDefendHero3Level(Long defendHero3Level) {
        this.defendHero3Level = defendHero3Level;
    }

    public Long getDefendHero1Star() {
        return defendHero1Star;
    }

    public void setDefendHero1Star(Long defendHero1Star) {
        this.defendHero1Star = defendHero1Star;
    }

    public Long getDefendHero2Star() {
        return defendHero2Star;
    }

    public void setDefendHero2Star(Long defendHero2Star) {
        this.defendHero2Star = defendHero2Star;
    }

    public Long getDefendHero3Star() {
        return defendHero3Star;
    }

    public void setDefendHero3Star(Long defendHero3Star) {
        this.defendHero3Star = defendHero3Star;
    }

    public Long getDefendTotalStar() {
        return defendTotalStar;
    }

    public void setDefendTotalStar(Long defendTotalStar) {
        this.defendTotalStar = defendTotalStar;
    }

    public Long getAttackHp() {
        return attackHp;
    }

    public void setAttackHp(Long attackHp) {
        this.attackHp = attackHp;
    }

    public Long getDefendHp() {
        return defendHp;
    }

    public void setDefendHp(Long defendHp) {
        this.defendHp = defendHp;
    }

    public Long getNpc() {
        return npc;
    }

    public void setNpc(Long npc) {
        this.npc = npc;
    }

    public String getAllSkillInfo() {
        return allSkillInfo;
    }

    public void setAllSkillInfo(String allSkillInfo) {
        this.allSkillInfo = allSkillInfo;
    }

    public Long getResult() {
        return result;
    }

    public void setResult(Long result) {
        this.result = result;
    }
}