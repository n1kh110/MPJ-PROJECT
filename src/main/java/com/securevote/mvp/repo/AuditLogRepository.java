package com.securevote.mvp.repo;

import com.securevote.mvp.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findTop30ByOrderByCreatedAtDesc();
}
