package com.stzb.helper.model;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TeamUserRepository extends JpaRepository<TeamUser, Integer> {

    List<TeamUser> findByGroup(String group);

    @Query("SELECT DISTINCT t.group FROM TeamUser t")
    List<String> findDistinctGroups();

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM TeamUser t WHERE t.id NOT IN :ids")
    void deleteByIdNotIn(@Param("ids") List<Integer> ids);
}