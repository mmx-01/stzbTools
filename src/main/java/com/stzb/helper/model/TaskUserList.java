package com.stzb.helper.model;

public class TaskUserList {

    private Integer id;
    private String name;
    private String group;
    private Integer atkNum;
    private Integer disNum;
    private Integer atkTeamNum;
    private Integer disTeamNum;

    public TaskUserList() {
        this.atkNum = 0;
        this.disNum = 0;
        this.atkTeamNum = 0;
        this.disTeamNum = 0;
    }

    public TaskUserList(Integer id, String name, String group) {
        this.id = id;
        this.name = name;
        this.group = group;
        this.atkNum = 0;
        this.disNum = 0;
        this.atkTeamNum = 0;
        this.disTeamNum = 0;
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

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public Integer getAtkNum() {
        return atkNum;
    }

    public void setAtkNum(Integer atkNum) {
        this.atkNum = atkNum;
    }

    public Integer getDisNum() {
        return disNum;
    }

    public void setDisNum(Integer disNum) {
        this.disNum = disNum;
    }

    public Integer getAtkTeamNum() {
        return atkTeamNum;
    }

    public void setAtkTeamNum(Integer atkTeamNum) {
        this.atkTeamNum = atkTeamNum;
    }

    public Integer getDisTeamNum() {
        return disTeamNum;
    }

    public void setDisTeamNum(Integer disTeamNum) {
        this.disTeamNum = disTeamNum;
    }
}