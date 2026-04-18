package com.securevote.mvp.repo;

import com.securevote.mvp.model.Election;
import com.securevote.mvp.model.ElectionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ElectionRepository extends JpaRepository<Election, Long> {
    List<Election> findByStatusOrderByCreatedAtDesc(ElectionStatus status);
    List<Election> findAllByOrderByCreatedAtDesc();
}
