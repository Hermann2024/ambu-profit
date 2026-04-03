package com.profitambu.user.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PrescriberRepository extends JpaRepository<PrescriberEntity, String> {
    List<PrescriberEntity> findByTenantIdOrderByNameAsc(String tenantId);
}
