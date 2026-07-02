package com.stzb.helper.model;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Report, Integer> {

    long countByWid(Integer wid);

    @Modifying
    @Query("DELETE FROM Report r WHERE r.wid = :wid")
    void deleteByWid(@Param("wid") Integer wid);

    @Query("SELECT COUNT(DISTINCT r.attackBaseHeroid) FROM Report r WHERE r.wid = :wid AND r.attackName = :name AND r.garrison = :garrison")
    long countDistinctAttackBaseHeroid(@Param("wid") Integer wid, @Param("name") String name, @Param("garrison") Integer garrison);

    @Query("SELECT COUNT(r) FROM Report r WHERE r.wid = :wid AND r.attackName = :name AND r.garrison = :garrison")
    long countByWidAndAttackNameAndGarrison(@Param("wid") Integer wid, @Param("name") String name, @Param("garrison") Integer garrison);
}