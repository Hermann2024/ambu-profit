package com.profitambu.cpam.persistence;

import com.profitambu.cpam.domain.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByTenantId(String tenantId);
    List<AuditLog> findByTenantIdAndCreatedAtAfter(String tenantId, LocalDateTime date);
    List<AuditLog> findByEntityTypeAndEntityId(String entityType, Long entityId);
}
