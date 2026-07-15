package com.stzb.helper.model;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeamUserWuBaselineRepository extends JpaRepository<TeamUserWuBaseline, TeamUserWuBaseline.TeamUserWuBaselineId> {

    Optional<TeamUserWuBaseline> findByUserIdAndWeekKey(Integer userId, String weekKey);

    List<TeamUserWuBaseline> findByWeekKey(String weekKey);
}
