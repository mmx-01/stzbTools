package com.stzb.helper.model;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StzbGearRepository extends JpaRepository<StzbGear, Integer> {
    Optional<StzbGear> findByName(String name);
    List<StzbGear> findByNameContaining(String name);
}
