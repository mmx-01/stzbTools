package com.stzb.helper.model;

import jakarta.persistence.*;

@Entity
@Table(name = "team_user")
public class TeamUser {

    @Id
    @Column(name = "id")
    private Integer id;

    @Column(name = "name")
    private String name;

    @Column(name = "contribute_total")
    private Integer contributeTotal;

    @Column(name = "contribute_week")
    private Integer contributeWeek;

    @Column(name = "pos")
    private Integer pos;

    @Column(name = "power")
    private Integer power;

    @Column(name = "wu")
    private Integer wu;

    @Column(name = "`group`")
    private String group;

    @Column(name = "join_time")
    private Integer joinTime;

    public TeamUser() {
    }

    public TeamUser(Integer id, String name, Integer contributeTotal, Integer contributeWeek,
                    Integer pos, Integer power, Integer wu, String group, Integer joinTime) {
        this.id = id;
        this.name = name;
        this.contributeTotal = contributeTotal;
        this.contributeWeek = contributeWeek;
        this.pos = pos;
        this.power = power;
        this.wu = wu;
        this.group = group;
        this.joinTime = joinTime;
    }

    public static TeamUser fromJsonArray(Object[] data) {
        if (data.length < 31) {
            return new TeamUser();
        }

        String group = data[13] != null ? data[13].toString() : "";
        if (group.isEmpty()) {
            group = "未分组";
        }

        return new TeamUser(
                toInt(data[0]),
                data[1] != null ? data[1].toString() : "",
                toInt(data[2]),
                toInt(data[7]),
                toInt(data[6]),
                toInt(data[8]),
                toInt(data[10]),
                group,
                toInt(data[30])
        );
    }

    private static Integer toInt(Object obj) {
        if (obj == null) return 0;
        if (obj instanceof Number) {
            return ((Number) obj).intValue();
        }
        try {
            return Integer.parseInt(obj.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getContributeTotal() {
        return contributeTotal;
    }

    public void setContributeTotal(Integer contributeTotal) {
        this.contributeTotal = contributeTotal;
    }

    public Integer getContributeWeek() {
        return contributeWeek;
    }

    public void setContributeWeek(Integer contributeWeek) {
        this.contributeWeek = contributeWeek;
    }

    public Integer getPos() {
        return pos;
    }

    public void setPos(Integer pos) {
        this.pos = pos;
    }

    public Integer getPower() {
        return power;
    }

    public void setPower(Integer power) {
        this.power = power;
    }

    public Integer getWu() {
        return wu;
    }

    public void setWu(Integer wu) {
        this.wu = wu;
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public Integer getJoinTime() {
        return joinTime;
    }

    public void setJoinTime(Integer joinTime) {
        this.joinTime = joinTime;
    }
}