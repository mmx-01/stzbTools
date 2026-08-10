package com.stzb.helper.model;

import jakarta.persistence.*;

@Entity
@Table(name = "report")
public class Report {

    @Column(name = "aiid")
    private String aiid;

    @Column(name = "all_exp")
    private String allExp;

    @Column(name = "all_skill_info")
    private String allSkillInfo;

    @Column(name = "ambush")
    private Integer ambush;

    @Column(name = "attack_advance")
    private String attackAdvance;

    @Column(name = "attack_all_hero_info")
    private String attackAllHeroInfo;

    @Column(name = "attack_all_surface")
    private String attackAllSurface;

    @Column(name = "attack_army_group")
    private String attackArmyGroup;

    @Column(name = "attack_base_heroid")
    private Integer attackBaseHeroid;

    @Column(name = "attack_base_level")
    private Integer attackBaseLevel;

    @Column(name = "attack_clan_name")
    private String attackClanName;

    @Column(name = "attack_clanid")
    private Integer attackClanid;

    @Column(name = "attack_fight_event_count")
    private Integer attackFightEventCount;

    @Column(name = "attack_fight_event_facade")
    private Integer attackFightEventFacade;

    @Column(name = "attack_help_id")
    private String attackHelpID;

    @Column(name = "attack_hero_policy")
    private String attackHeroPolicy;

    @Column(name = "attack_hero_type")
    private String attackHeroType;

    @Column(name = "attack_hero_type_advance")
    private String attackHeroTypeAdvance;

    @Column(name = "attack_hp")
    private Integer attackHp;

    @Column(name = "attack_idu")
    private String attackIdu;

    @Column(name = "attack_name")
    private String attackName;

    @Column(name = "attack_role_id")
    private String attackRoleID;

    @Column(name = "attack_ship_type")
    private Integer attackShipType;

    @Column(name = "attack_union_name")
    private String attackUnionName;

    @Column(name = "attack_union_official")
    private Integer attackUnionOfficial;

    @Column(name = "attack_unionid")
    private Integer attackUnionid;

    @Column(name = "attacker_army_effect")
    private String attackerArmyEffect;

    @Column(name = "attacker_base_hero_detail")
    private String attackerBaseHeroDetail;

    @Column(name = "attacker_force")
    private Integer attackerForce;

    @Column(name = "attacker_gear_info")
    private String attackerGearInfo;

    @Column(name = "attacker_gongxun")
    private Integer attackerGongxun;

    @Column(name = "attacker_life_end_time")
    private String attackerLifeEndTime;

    @Column(name = "attacker_machine_stat_info")
    private String attackerMachineStatInfo;

    @Column(name = "attacker_surface")
    private String attackerSurface;

    @Column(name = "attacker_xwc")
    private Integer attackerXwc;

    @Column(name = "bandit")
    private Integer bandit;

    @Id
    @Column(name = "battle_id")
    private Integer battleID;

    @Column(name = "battle_scenes")
    private Integer battleScenes;

    @Column(name = "block_id")
    private Integer blockID;

    @Column(name = "borrow_land")
    private Integer borrowLand;

    @Column(name = "city_type")
    private Integer cityType;

    @Column(name = "defend_advance")
    private String defendAdvance;

    @Column(name = "defend_all_hero_info")
    private String defendAllHeroInfo;

    @Column(name = "defend_all_surface")
    private String defendAllSurface;

    @Column(name = "defend_army_group")
    private String defendArmyGroup;

    @Column(name = "defend_base_heroid")
    private Integer defendBaseHeroid;

    @Column(name = "defend_base_level")
    private Integer defendBaseLevel;

    @Column(name = "defend_clan_name")
    private String defendClanName;

    @Column(name = "defend_clanid")
    private Integer defendClanid;

    @Column(name = "defend_fight_event_count")
    private Integer defendFightEventCount;

    @Column(name = "defend_fight_event_facade")
    private Integer defendFightEventFacade;

    @Column(name = "defend_help_id")
    private String defendHelpID;

    @Column(name = "defend_hero_policy")
    private String defendHeroPolicy;

    @Column(name = "defend_hero_type")
    private String defendHeroType;

    @Column(name = "defend_hero_type_advance")
    private String defendHeroTypeAdvance;

    @Column(name = "defend_hp")
    private Integer defendHp;

    @Column(name = "defend_idu")
    private String defendIdu;

    @Column(name = "defend_name")
    private String defendName;

    @Column(name = "defend_role_id")
    private String defendRoleID;

    @Column(name = "defend_ship_type")
    private Integer defendShipType;

    @Column(name = "defend_union_name")
    private String defendUnionName;

    @Column(name = "defend_union_official")
    private Integer defendUnionOfficial;

    @Column(name = "defend_unionid")
    private Integer defendUnionid;

    @Column(name = "defender_army_effect")
    private String defenderArmyEffect;

    @Column(name = "defender_base_hero_detail")
    private String defenderBaseHeroDetail;

    @Column(name = "defender_force")
    private Integer defenderForce;

    @Column(name = "defender_gear_info")
    private String defenderGearInfo;

    @Column(name = "defender_gongxun")
    private Integer defenderGongxun;

    @Column(name = "defender_life_end_time")
    private String defenderLifeEndTime;

    @Column(name = "defender_machine_stat_info")
    private String defenderMachineStatInfo;

    @Column(name = "defender_surface")
    private String defenderSurface;

    @Column(name = "defender_xwc")
    private Integer defenderXwc;

    @Column(name = "extra_result")
    private Integer extraResult;

    @Column(name = "fight_type")
    private Integer fightType;

    @Column(name = "first_occupy_lvn_land")
    private Integer firstOccupyLvnLand;

    @Column(name = "garrison")
    private Integer garrison;

    @Column(name = "huangjin_convert")
    private Integer huangjinConvert;

    @Column(name = "in_night_mode")
    private Integer inNightMode;

    @Column(name = "is_ai")
    private Integer isAi;

    @Column(name = "is_shared")
    private Integer isShared;

    @Column(name = "lose_tips")
    private String loseTips;

    @Column(name = "machine_effect")
    private String machineEffect;

    @Column(name = "military")
    private Integer military;

    @Column(name = "military_effect")
    private Integer militaryEffect;

    @Column(name = "mvp_svp_pos")
    private String mvpSvpPos;

    @Column(name = "nation_member_union_info")
    private String nationMemberUnionInfo;

    @Column(name = "no_owner_res")
    private Integer noOwnerRes;

    @Column(name = "npc")
    private Integer npc;

    @Column(name = "press_attack")
    private Integer pressAttack;

    @Column(name = "reference_count")
    private Integer referenceCount;

    @Column(name = "res_type")
    private Integer resType;

    @Column(name = "result")
    private Integer result;

    @Column(name = "rob")
    private Integer rob;

    @Column(name = "sand_extra_info")
    private String sandExtraInfo;

    @Column(name = "ship_effect")
    private Integer shipEffect;

    @Column(name = "tech_jian_jun_effect")
    private Integer techJianJunEffect;

    @Column(name = "tech_quan_xiang_effect")
    private Integer techQuanXiangEffect;

    @Column(name = "time")
    private Integer time;

    @Column(name = "weather")
    private Integer weather;

    @Column(name = "wid")
    private Integer wid;

    @Column(name = "wid_name")
    private String widName;

    @Column(name = "world_npc_army")
    private String worldNpcArmy;

    @Column(name = "yi_ling_press_attack")
    private Integer yiLingPressAttack;

    public Report() {
    }

    public Integer getWid() {
        return wid;
    }

    public void setWid(Integer wid) {
        this.wid = wid;
    }

    public String getWidName() {
        return widName;
    }

    public void setWidName(String widName) {
        this.widName = widName;
    }

    public Integer getBattleId() {
        return battleID;
    }

    public void setBattleId(Integer battleId) {
        this.battleID = battleId;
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

    public Integer getGarrison() {
        return garrison;
    }

    public void setGarrison(Integer garrison) {
        this.garrison = garrison;
    }

    public Integer getAttackBaseHeroid() {
        return attackBaseHeroid;
    }

    public void setAttackBaseHeroid(Integer attackBaseHeroid) {
        this.attackBaseHeroid = attackBaseHeroid;
    }
}