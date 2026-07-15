package com.stzb.helper.model;

import jakarta.persistence.*;

import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "team_user_wu_baseline")
@IdClass(TeamUserWuBaseline.TeamUserWuBaselineId.class)
public class TeamUserWuBaseline {

    @Id
    @Column(name = "user_id")
    private Integer userId;

    @Id
    @Column(name = "week_key")
    private String weekKey;

    @Column(name = "baseline_wu")
    private Integer baselineWu;

    @Column(name = "created_at")
    private Long createdAt;

    public TeamUserWuBaseline() {
    }

    public TeamUserWuBaseline(Integer userId, String weekKey, Integer baselineWu, Long createdAt) {
        this.userId = userId;
        this.weekKey = weekKey;
        this.baselineWu = baselineWu;
        this.createdAt = createdAt;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getWeekKey() {
        return weekKey;
    }

    public void setWeekKey(String weekKey) {
        this.weekKey = weekKey;
    }

    public Integer getBaselineWu() {
        return baselineWu;
    }

    public void setBaselineWu(Integer baselineWu) {
        this.baselineWu = baselineWu;
    }

    public Long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Long createdAt) {
        this.createdAt = createdAt;
    }

    public static class TeamUserWuBaselineId implements Serializable {
        private Integer userId;
        private String weekKey;

        public TeamUserWuBaselineId() {
        }

        public TeamUserWuBaselineId(Integer userId, String weekKey) {
            this.userId = userId;
            this.weekKey = weekKey;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            TeamUserWuBaselineId that = (TeamUserWuBaselineId) o;
            return Objects.equals(userId, that.userId) && Objects.equals(weekKey, that.weekKey);
        }

        @Override
        public int hashCode() {
            return Objects.hash(userId, weekKey);
        }
    }
}
