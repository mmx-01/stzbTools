package com.stzb.helper.model;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HeroReferenceRepository extends JpaRepository<HeroReference, Long> {

    List<HeroReference> findAllByOrderByHeroIdAsc();
}
