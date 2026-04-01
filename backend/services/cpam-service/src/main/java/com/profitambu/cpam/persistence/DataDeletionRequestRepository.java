package com.profitambu.cpam.persistence;

import com.profitambu.cpam.domain.DataDeletionRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DataDeletionRequestRepository extends JpaRepository<DataDeletionRequest, Long> {
    List<DataDeletionRequest> findByStatus(String status);
    List<DataDeletionRequest> findByTenantIdAndUserId(String tenantId, String userId);
}
