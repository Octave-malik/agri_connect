package com.agri.service;

import com.agri.model.AuditLog;
import com.agri.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditLogService {
    private final AuditLogRepository auditLogRepository;

    public AuditLog save(AuditLog log) {
        return auditLogRepository.save(log);
    }
}
