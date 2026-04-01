package com.profitambu.cpam.persistence;

import com.profitambu.cpam.domain.GdprConsent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GdprConsentRepository extends JpaRepository<GdprConsent, Long> {
    Optional<GdprConsent> findByTenantIdAndUserIdAndConsentType(String tenantId, String userId, String consentType);
    List<GdprConsent> findByTenantIdAndUserId(String tenantId, String userId);
}
