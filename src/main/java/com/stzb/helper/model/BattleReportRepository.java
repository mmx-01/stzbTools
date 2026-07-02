package com.stzb.helper.model;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BattleReportRepository extends JpaRepository<BattleReport, Long> {

    BattleReport findByBattleId(Long battleId);
}