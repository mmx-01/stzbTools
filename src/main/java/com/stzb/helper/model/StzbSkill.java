package com.stzb.helper.model;

import jakarta.persistence.*;

@Entity
@Table(name = "stzb_skills")
public class StzbSkill {

    @Id
    @Column(name = "id")
    private Integer id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "`type`")
    private String type;

    @Column(name = "soldierType")
    private String soldierType;

    @Column(name = "targetType")
    private String targetType;

    @Column(name = "targetShow")
    private String targetShow;

    @Column(name = "`desc`", columnDefinition = "TEXT")
    private String desc;

    @Column(name = "desc_level1", columnDefinition = "TEXT")
    private String descLevel1;

    @Column(name = "distance")
    private Integer distance;

    @Column(name = "effect")
    private String effect;

    @Column(name = "zfQuality")
    private String zfQuality;

    @Column(name = "probability")
    private String probability;

    @Column(name = "isAppear")
    private String isAppear;

    @Column(name = "skillCount")
    private Integer skillCount;

    @Column(name = "studyDesc", columnDefinition = "TEXT")
    private String studyDesc;

    @Column(name = "studyDesc2", columnDefinition = "TEXT")
    private String studyDesc2;

    @Column(name = "studyStar")
    private Integer studyStar;

    @Column(name = "notice")
    private String notice;

    @Column(name = "dismantling", columnDefinition = "TEXT")
    private String dismantling;

    @Column(name = "disassembleHero1")
    private String disassembleHero1;

    @Column(name = "disassembleHero2")
    private String disassembleHero2;

    @Column(name = "disassembleHero3")
    private String disassembleHero3;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getSoldierType() { return soldierType; }
    public void setSoldierType(String soldierType) { this.soldierType = soldierType; }
    public String getTargetType() { return targetType; }
    public void setTargetType(String targetType) { this.targetType = targetType; }
    public String getTargetShow() { return targetShow; }
    public void setTargetShow(String targetShow) { this.targetShow = targetShow; }
    public String getDesc() { return desc; }
    public void setDesc(String desc) { this.desc = desc; }
    public String getDescLevel1() { return descLevel1; }
    public void setDescLevel1(String descLevel1) { this.descLevel1 = descLevel1; }
    public Integer getDistance() { return distance; }
    public void setDistance(Integer distance) { this.distance = distance; }
    public String getEffect() { return effect; }
    public void setEffect(String effect) { this.effect = effect; }
    public String getZfQuality() { return zfQuality; }
    public void setZfQuality(String zfQuality) { this.zfQuality = zfQuality; }
    public String getProbability() { return probability; }
    public void setProbability(String probability) { this.probability = probability; }
    public String getIsAppear() { return isAppear; }
    public void setIsAppear(String isAppear) { this.isAppear = isAppear; }
    public Integer getSkillCount() { return skillCount; }
    public void setSkillCount(Integer skillCount) { this.skillCount = skillCount; }
    public String getStudyDesc() { return studyDesc; }
    public void setStudyDesc(String studyDesc) { this.studyDesc = studyDesc; }
    public String getStudyDesc2() { return studyDesc2; }
    public void setStudyDesc2(String studyDesc2) { this.studyDesc2 = studyDesc2; }
    public Integer getStudyStar() { return studyStar; }
    public void setStudyStar(Integer studyStar) { this.studyStar = studyStar; }
    public String getNotice() { return notice; }
    public void setNotice(String notice) { this.notice = notice; }
    public String getDismantling() { return dismantling; }
    public void setDismantling(String dismantling) { this.dismantling = dismantling; }
    public String getDisassembleHero1() { return disassembleHero1; }
    public void setDisassembleHero1(String disassembleHero1) { this.disassembleHero1 = disassembleHero1; }
    public String getDisassembleHero2() { return disassembleHero2; }
    public void setDisassembleHero2(String disassembleHero2) { this.disassembleHero2 = disassembleHero2; }
    public String getDisassembleHero3() { return disassembleHero3; }
    public void setDisassembleHero3(String disassembleHero3) { this.disassembleHero3 = disassembleHero3; }
}
