package com.stzb.helper.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "stzb_heroes")
public class StzbHero {

    @Id
    @Column(name = "id")
    private Integer id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "uniqueName")
    private String uniqueName;

    @Column(name = "iconId")
    private Integer iconId;

    @Column(name = "country")
    private String country;

    @Column(name = "sex")
    private String sex;

    @Column(name = "quality")
    private String quality;

    @Column(name = "`desc`", columnDefinition = "TEXT")
    private String desc;

    @Column(name = "share_desc")
    private String shareDesc;

    @Column(name = "`type`")
    private String type;

    @Column(name = "type_availible")
    private String typeAvailible;

    @Column(name = "cost")
    private BigDecimal cost;

    @Column(name = "distance")
    private Integer distance;

    @Column(name = "base_hero_id")
    private String baseHeroId;

    @Column(name = "attack")
    private BigDecimal attack;

    @Column(name = "`def`")
    private BigDecimal def;

    @Column(name = "speed")
    private BigDecimal speed;

    @Column(name = "ruse")
    private BigDecimal ruse;

    @Column(name = "siege")
    private BigDecimal siege;

    @Column(name = "attGrow")
    private BigDecimal attGrow;

    @Column(name = "defGrow")
    private BigDecimal defGrow;

    @Column(name = "speedGrow")
    private BigDecimal speedGrow;

    @Column(name = "ruseGrow")
    private BigDecimal ruseGrow;

    @Column(name = "siegeGrow")
    private BigDecimal siegeGrow;

    @Column(name = "methodId")
    private Integer methodId;

    @Column(name = "methodName")
    private String methodName;

    @Column(name = "methodDesc", columnDefinition = "TEXT")
    private String methodDesc;

    @Column(name = "methodId1")
    private Integer methodId1;

    @Column(name = "methodName1")
    private String methodName1;

    @Column(name = "methodDesc1", columnDefinition = "TEXT")
    private String methodDesc1;

    @Column(name = "methodId2")
    private Integer methodId2;

    @Column(name = "methodName2")
    private String methodName2;

    @Column(name = "methodDesc2", columnDefinition = "TEXT")
    private String methodDesc2;

    @Column(name = "policyId")
    private Integer policyId;

    @Column(name = "policyName")
    private String policyName;

    @Column(name = "policyDesc", columnDefinition = "TEXT")
    private String policyDesc;

    @Column(name = "groupId")
    private String groupId;

    @Column(name = "groupName")
    private String groupName;

    @Column(name = "`group`", columnDefinition = "TEXT")
    private String group;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getUniqueName() { return uniqueName; }
    public void setUniqueName(String uniqueName) { this.uniqueName = uniqueName; }
    public Integer getIconId() { return iconId; }
    public void setIconId(Integer iconId) { this.iconId = iconId; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public String getSex() { return sex; }
    public void setSex(String sex) { this.sex = sex; }
    public String getQuality() { return quality; }
    public void setQuality(String quality) { this.quality = quality; }
    public String getDesc() { return desc; }
    public void setDesc(String desc) { this.desc = desc; }
    public String getShareDesc() { return shareDesc; }
    public void setShareDesc(String shareDesc) { this.shareDesc = shareDesc; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getTypeAvailible() { return typeAvailible; }
    public void setTypeAvailible(String typeAvailible) { this.typeAvailible = typeAvailible; }
    public BigDecimal getCost() { return cost; }
    public void setCost(BigDecimal cost) { this.cost = cost; }
    public Integer getDistance() { return distance; }
    public void setDistance(Integer distance) { this.distance = distance; }
    public String getBaseHeroId() { return baseHeroId; }
    public void setBaseHeroId(String baseHeroId) { this.baseHeroId = baseHeroId; }
    public BigDecimal getAttack() { return attack; }
    public void setAttack(BigDecimal attack) { this.attack = attack; }
    public BigDecimal getDef() { return def; }
    public void setDef(BigDecimal def) { this.def = def; }
    public BigDecimal getSpeed() { return speed; }
    public void setSpeed(BigDecimal speed) { this.speed = speed; }
    public BigDecimal getRuse() { return ruse; }
    public void setRuse(BigDecimal ruse) { this.ruse = ruse; }
    public BigDecimal getSiege() { return siege; }
    public void setSiege(BigDecimal siege) { this.siege = siege; }
    public BigDecimal getAttGrow() { return attGrow; }
    public void setAttGrow(BigDecimal attGrow) { this.attGrow = attGrow; }
    public BigDecimal getDefGrow() { return defGrow; }
    public void setDefGrow(BigDecimal defGrow) { this.defGrow = defGrow; }
    public BigDecimal getSpeedGrow() { return speedGrow; }
    public void setSpeedGrow(BigDecimal speedGrow) { this.speedGrow = speedGrow; }
    public BigDecimal getRuseGrow() { return ruseGrow; }
    public void setRuseGrow(BigDecimal ruseGrow) { this.ruseGrow = ruseGrow; }
    public BigDecimal getSiegeGrow() { return siegeGrow; }
    public void setSiegeGrow(BigDecimal siegeGrow) { this.siegeGrow = siegeGrow; }
    public Integer getMethodId() { return methodId; }
    public void setMethodId(Integer methodId) { this.methodId = methodId; }
    public String getMethodName() { return methodName; }
    public void setMethodName(String methodName) { this.methodName = methodName; }
    public String getMethodDesc() { return methodDesc; }
    public void setMethodDesc(String methodDesc) { this.methodDesc = methodDesc; }
    public Integer getMethodId1() { return methodId1; }
    public void setMethodId1(Integer methodId1) { this.methodId1 = methodId1; }
    public String getMethodName1() { return methodName1; }
    public void setMethodName1(String methodName1) { this.methodName1 = methodName1; }
    public String getMethodDesc1() { return methodDesc1; }
    public void setMethodDesc1(String methodDesc1) { this.methodDesc1 = methodDesc1; }
    public Integer getMethodId2() { return methodId2; }
    public void setMethodId2(Integer methodId2) { this.methodId2 = methodId2; }
    public String getMethodName2() { return methodName2; }
    public void setMethodName2(String methodName2) { this.methodName2 = methodName2; }
    public String getMethodDesc2() { return methodDesc2; }
    public void setMethodDesc2(String methodDesc2) { this.methodDesc2 = methodDesc2; }
    public Integer getPolicyId() { return policyId; }
    public void setPolicyId(Integer policyId) { this.policyId = policyId; }
    public String getPolicyName() { return policyName; }
    public void setPolicyName(String policyName) { this.policyName = policyName; }
    public String getPolicyDesc() { return policyDesc; }
    public void setPolicyDesc(String policyDesc) { this.policyDesc = policyDesc; }
    public String getGroupId() { return groupId; }
    public void setGroupId(String groupId) { this.groupId = groupId; }
    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }
    public String getGroup() { return group; }
    public void setGroup(String group) { this.group = group; }
}
