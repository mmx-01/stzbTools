package com.stzb.helper.model;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StzbSkillRepository extends JpaRepository<StzbSkill, Integer> {
    Optional<StzbSkill> findByName(String name);
    List<StzbSkill> findByNameContaining(String name);
}
