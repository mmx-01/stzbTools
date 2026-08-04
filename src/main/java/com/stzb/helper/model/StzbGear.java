package com.stzb.helper.model;

import jakarta.persistence.*;

@Entity
@Table(name = "stzb_gears")
public class StzbGear {

    @Id
    @Column(name = "id")
    private Integer id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "`type`")
    private String type;

    @Column(name = "quality")
    private String quality;

    @Column(name = "skillName")
    private String skillName;

    @Column(name = "skillDesc", columnDefinition = "TEXT")
    private String skillDesc;

    @Column(name = "`desc`", columnDefinition = "TEXT")
    private String desc;

    @Column(name = "obtain")
    private String obtain;

    @Column(name = "`condition`")
    private String condition;

    @Column(name = "featureGroup")
    private Integer featureGroup;

    @Column(name = "woodForge")
    private Integer woodForge;

    @Column(name = "ironForge")
    private Integer ironForge;

    @Column(name = "woodAdvance")
    private Integer woodAdvance;

    @Column(name = "ironAdvance")
    private Integer ironAdvance;

    @Column(name = "woodEnchant")
    private String woodEnchant;

    @Column(name = "ironEnchant")
    private String ironEnchant;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getQuality() { return quality; }
    public void setQuality(String quality) { this.quality = quality; }
    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }
    public String getSkillDesc() { return skillDesc; }
    public void setSkillDesc(String skillDesc) { this.skillDesc = skillDesc; }
    public String getDesc() { return desc; }
    public void setDesc(String desc) { this.desc = desc; }
    public String getObtain() { return obtain; }
    public void setObtain(String obtain) { this.obtain = obtain; }
    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }
    public Integer getFeatureGroup() { return featureGroup; }
    public void setFeatureGroup(Integer featureGroup) { this.featureGroup = featureGroup; }
    public Integer getWoodForge() { return woodForge; }
    public void setWoodForge(Integer woodForge) { this.woodForge = woodForge; }
    public Integer getIronForge() { return ironForge; }
    public void setIronForge(Integer ironForge) { this.ironForge = ironForge; }
    public Integer getWoodAdvance() { return woodAdvance; }
    public void setWoodAdvance(Integer woodAdvance) { this.woodAdvance = woodAdvance; }
    public Integer getIronAdvance() { return ironAdvance; }
    public void setIronAdvance(Integer ironAdvance) { this.ironAdvance = ironAdvance; }
    public String getWoodEnchant() { return woodEnchant; }
    public void setWoodEnchant(String woodEnchant) { this.woodEnchant = woodEnchant; }
    public String getIronEnchant() { return ironEnchant; }
    public void setIronEnchant(String ironEnchant) { this.ironEnchant = ironEnchant; }
}
