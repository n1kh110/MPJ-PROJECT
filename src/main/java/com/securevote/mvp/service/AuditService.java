package com.securevote.mvp.service;

import com.securevote.mvp.model.AuditLog;
import com.securevote.mvp.repo.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditService {
    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(String actor, String action, String details) {
        auditLogRepository.save(new AuditLog(actor, action, details));
    }

    public List<AuditLog> latest() {
        return auditLogRepository.findTop30ByOrderByCreatedAtDesc();
    }
}
