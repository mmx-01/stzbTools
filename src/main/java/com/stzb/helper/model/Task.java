package com.stzb.helper.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "task")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "status")
    private Integer status;

    @Column(name = "name")
    private String name;

    @Column(name = "time")
    private Integer time;

    @Column(name = "pos")
    private Integer pos;

    @Column(name = "target", columnDefinition = "TEXT")
    private String target;

    @Column(name = "target_user_num")
    private Integer targetUserNum;

    @Column(name = "complete_user_num")
    private Integer completeUserNum;

    @Column(name = "user_list", columnDefinition = "TEXT")
    private String userList;

    public Task() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getTime() {
        return time;
    }

    public void setTime(Integer time) {
        this.time = time;
    }

    public Integer getPos() {
        return pos;
    }

    public void setPos(Integer pos) {
        this.pos = pos;
    }

    public String getTarget() {
        return target;
    }

    public void setTarget(String target) {
        this.target = target;
    }

    public Integer getTargetUserNum() {
        return targetUserNum;
    }

    public void setTargetUserNum(Integer targetUserNum) {
        this.targetUserNum = targetUserNum;
    }

    public Integer getCompleteUserNum() {
        return completeUserNum;
    }

    public void setCompleteUserNum(Integer completeUserNum) {
        this.completeUserNum = completeUserNum;
    }

    public String getUserList() {
        return userList;
    }

    public void setUserList(String userList) {
        this.userList = userList;
    }

    public static Integer toTaskPos(String[] pos) {
        if (pos.length != 2) {
            return 0;
        }
        try {
            int part1 = Integer.parseInt(pos[0]);
            int part2 = Integer.parseInt(pos[1]);
            String part2Str = String.format("%04d", part2);
            String resultStr = part1 + part2Str;
            return Integer.parseInt(resultStr);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}