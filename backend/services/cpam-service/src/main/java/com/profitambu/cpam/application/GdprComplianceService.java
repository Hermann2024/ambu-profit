package com.profitambu.cpam.application;

import com.profitambu.cpam.domain.GdprConsent;
import com.profitambu.cpam.domain.DataDeletionRequest;
import com.profitambu.cpam.persistence.GdprConsentRepository;
import com.profitambu.cpam.persistence.DataDeletionRequestRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class GdprComplianceService {

    private final GdprConsentRepository gdprConsentRepository;
    private final DataDeletionRequestRepository dataDeletionRequestRepository;

    public GdprComplianceService(GdprConsentRepository gdprConsentRepository, DataDeletionRequestRepository dataDeletionRequestRepository) {
        this.gdprConsentRepository = gdprConsentRepository;
        this.dataDeletionRequestRepository = dataDeletionRequestRepository;
    }

    // ===== CONSENT MANAGEMENT =====
    public GdprConsent recordConsent(String tenantId, String userId, String consentType, Boolean granted, String ipAddress, String userAgent) {
        Optional<GdprConsent> existing = gdprConsentRepository.findByTenantIdAndUserIdAndConsentType(tenantId, userId, consentType);
        
        GdprConsent consent;
        if (existing.isPresent()) {
            consent = existing.get();
            if (!granted) {
                consent.setRevokedAt(LocalDateTime.now());
            } else {
                consent.setGrantedAt(LocalDateTime.now());
                consent.setRevokedAt(null);
            }
        } else {
            consent = new GdprConsent(tenantId, userId, consentType, granted);
        }
        
        consent.setGranted(granted);
        consent.setIpAddress(ipAddress);
        consent.setUserAgent(userAgent);
        return gdprConsentRepository.save(consent);
    }

    public boolean hasConsent(String tenantId, String userId, String consentType) {
        Optional<GdprConsent> consent = gdprConsentRepository.findByTenantIdAndUserIdAndConsentType(tenantId, userId, consentType);
        return consent.isPresent() && consent.get().getGranted();
    }

    public List<GdprConsent> getUserConsents(String tenantId, String userId) {
        return gdprConsentRepository.findByTenantIdAndUserId(tenantId, userId);
    }

    // ===== DATA DELETION (RIGHT TO ERASURE) =====
    public DataDeletionRequest requestDataDeletion(String tenantId, String userId, String reason) {
        DataDeletionRequest request = new DataDeletionRequest(tenantId, userId, "RIGHT_TO_ERASURE");
        request.setReason(reason);
        
        // Describe what will be deleted
        Map<String, String> details = new HashMap<>();
        details.put("invoices", "All invoices for this user will be anonymized");
        details.put("claims", "All claims will be anonymized");
        details.put("auditLogs", "Kept for 3 years (legal requirement)");
        details.put("personalData", "Name, email, phone will be deleted");
        request.setDetails(details.toString());
        
        return dataDeletionRequestRepository.save(request);
    }

    public DataDeletionRequest requestAccountDeletion(String tenantId, String userId, String reason) {
        DataDeletionRequest request = new DataDeletionRequest(tenantId, userId, "ACCOUNT_DELETION");
        request.setReason(reason);
        request.setDetails("Full account and all associated data will be deleted after 30-day grace period");
        return dataDeletionRequestRepository.save(request);
    }

    public List<DataDeletionRequest> getPendingDeletionRequests() {
        return dataDeletionRequestRepository.findByStatus("PENDING");
    }

    public DataDeletionRequest executeDeletionRequest(Long requestId) {
        Optional<DataDeletionRequest> request = dataDeletionRequestRepository.findById(requestId);
        if (request.isPresent()) {
            DataDeletionRequest req = request.get();
            req.setStatus("IN_PROGRESS");
            dataDeletionRequestRepository.save(req);
            
            // TODO: Execute actual deletion (invoke service layer)
            // This would anonymize invoices, claims, etc.
            
            req.setStatus("COMPLETED");
            req.setCompletedAt(LocalDateTime.now());
            return dataDeletionRequestRepository.save(req);
        }
        throw new RuntimeException("Deletion request not found");
    }

    // ===== DATA EXPORT (DSAR - Data Subject Access Request) =====
    public Map<String, Object> exportUserData(String tenantId, String userId) {
        Map<String, Object> userData = new HashMap<>();
        
        userData.put("tenantId", tenantId);
        userData.put("userId", userId);
        userData.put("exportDate", LocalDateTime.now());
        userData.put("consents", getUserConsents(tenantId, userId));
        
        // TODO: Add invoices, claims, audit logs for this user
        userData.put("dataCategories", List.of(
            "Invoices",
            "Claims",
            "Documents",
            "Audit Logs",
            "Consent Records"
        ));
        
        return userData;
    }

    // ===== DATA RETENTION POLICY =====
    public void executeDataRetentionPolicy() {
        LocalDateTime threeYearsAgo = LocalDateTime.now().minusYears(3);
        LocalDateTime sixMonthsAgo = LocalDateTime.now().minusMonths(6);
        
        // TODO: Delete old temporary data
        // - Notifications older than 6 months
        // - Tracking data older than 3 years
        // - Documents marked for deletion
        
        // Keep: Audit logs (7 years), Invoices (CPAM requirement)
    }
}