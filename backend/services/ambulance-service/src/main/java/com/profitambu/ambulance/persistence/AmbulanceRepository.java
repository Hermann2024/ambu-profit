package com.profitambu.ambulance.persistence;

import com.profitambu.ambulance.domain.AmbulanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AmbulanceRepository extends JpaRepository<AmbulanceEntity, String> {
    List<AmbulanceEntity> findByTenantId(String tenantId);
    List<AmbulanceEntity> findByTenantIdAndStatus(String tenantId, AmbulanceStatus status);
}
