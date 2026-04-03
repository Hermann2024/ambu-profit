package com.profitambu.user.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InteractionRepository extends JpaRepository<InteractionEntity, String> {
    List<InteractionEntity> findByTenantIdAndPrescriberIdOrderByCreatedAtDesc(String tenantId, String prescriberId);
}
