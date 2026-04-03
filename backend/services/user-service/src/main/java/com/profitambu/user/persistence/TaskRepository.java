package com.profitambu.user.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<TaskEntity, String> {
    List<TaskEntity> findByTenantIdAndPrescriberIdOrderByDueAtAsc(String tenantId, String prescriberId);
    List<TaskEntity> findByTenantIdOrderByDueAtAsc(String tenantId);
}
