package com.profitambu.cpam.persistence;

import com.profitambu.cpam.domain.BillingOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BillingOptionRepository extends JpaRepository<BillingOption, Long> {
    Optional<BillingOption> findByTenantId(String tenantId);
}