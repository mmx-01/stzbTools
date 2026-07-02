package com.stzb.helper.model;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookDataRepository extends JpaRepository<BookData, Long> {

    Optional<BookData> findFirstByRoleNameAndServerOrderByCapturedAtDesc(String roleName, String server);

    List<BookData> findAllByOrderByCapturedAtDesc();
}
