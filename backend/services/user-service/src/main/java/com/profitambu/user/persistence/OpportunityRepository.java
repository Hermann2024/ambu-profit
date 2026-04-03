package com.profitambu.user.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OpportunityRepository extends JpaRepository<OpportunityEntity, String> {
    List<OpportunityEntity> findByTenantIdOrderByUpdatedAtDesc(String tenantId);
    List<OpportunityEntity> findByTenantIdAndPrescriberIdOrderByUpdatedAtDesc(String tenantId, String prescriberId);
}
