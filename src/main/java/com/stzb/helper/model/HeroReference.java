package com.stzb.helper.model;

import jakarta.persistence.*;

@Entity
@Table(name = "hero_reference")
public class HeroReference {

    @Id
    @Column(name = "hero_id")
    private Long heroId;

    @Column(name = "hero_name")
    private String heroName;

    @Column(name = "source")
    private String source;

    @Column(name = "source_cmd_id")
    private Integer sourceCmdId;

    @Column(name = "level")
    private Integer level;

    @Column(name = "star")
    private Integer star;

    @Column(name = "raw_hint", columnDefinition = "TEXT")
    private String rawHint;

    @Column(name = "updated_at")
    private Long updatedAt;

    public Long getHeroId() {
        return heroId;
    }

    public void setHeroId(Long heroId) {
        this.heroId = heroId;
    }

    public String getHeroName() {
        return heroName;
    }

    public void setHeroName(String heroName) {
        this.heroName = heroName;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public Integer getSourceCmdId() {
        return sourceCmdId;
    }

    public void setSourceCmdId(Integer sourceCmdId) {
        this.sourceCmdId = sourceCmdId;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public Integer getStar() {
        return star;
    }

    public void setStar(Integer star) {
        this.star = star;
    }

    public String getRawHint() {
        return rawHint;
    }

    public void setRawHint(String rawHint) {
        this.rawHint = rawHint;
    }

    public Long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Long updatedAt) {
        this.updatedAt = updatedAt;
    }
}
