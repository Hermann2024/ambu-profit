package com.profitambu.cpam.application;

import com.profitambu.cpam.domain.AuditLog;
import com.profitambu.cpam.persistence.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public AuditLog logAction(String userId, String tenantId, String action, String entityType, Long entityId) {
        AuditLog auditLog = new AuditLog(userId, tenantId, action, entityType, entityId);
        return auditLogRepository.save(auditLog);
    }

    public AuditLog logActionWithDetails(String userId, String tenantId, String action, String entityType, 
                                        Long entityId, String oldValues, String newValues) {
        AuditLog auditLog = new AuditLog(userId, tenantId, action, entityType, entityId);
        auditLog.setOldValues(oldValues);
        auditLog.setNewValues(newValues);
        return auditLogRepository.save(auditLog);
    }

    public List<AuditLog> getAuditLogsByTenant(String tenantId) {
        return auditLogRepository.findByTenantId(tenantId);
    }

    public List<AuditLog> getAuditLogsByTenantAndDate(String tenantId, LocalDateTime fromDate) {
        return auditLogRepository.findByTenantIdAndCreatedAtAfter(tenantId, fromDate);
    }

    public List<AuditLog> getAuditLogsByEntity(String entityType, Long entityId) {
        return auditLogRepository.findByEntityTypeAndEntityId(entityType, entityId);
    }
}