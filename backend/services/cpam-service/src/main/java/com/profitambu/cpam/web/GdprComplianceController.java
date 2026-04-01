package com.profitambu.cpam.web;

import com.profitambu.cpam.application.GdprComplianceService;
import com.profitambu.cpam.domain.DataDeletionRequest;
import com.profitambu.cpam.domain.GdprConsent;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cpam/gdpr")
public class GdprComplianceController {

    private final GdprComplianceService gdprComplianceService;

    public GdprComplianceController(GdprComplianceService gdprComplianceService) {
        this.gdprComplianceService = gdprComplianceService;
    }

    @PostMapping("/consents")
    public ResponseEntity<GdprConsent> recordConsent(
            @RequestParam String tenantId,
            @RequestParam String userId,
            @RequestParam String consentType,
            @RequestParam Boolean granted,
            HttpServletRequest request) {
        String ipAddress = getClientIp(request);
        String userAgent = request.getHeader("User-Agent");

        GdprConsent consent = gdprComplianceService.recordConsent(tenantId, userId, consentType, granted, ipAddress, userAgent);
        return ResponseEntity.ok(consent);
    }

    @GetMapping("/consents/{tenantId}/{userId}")
    public ResponseEntity<List<GdprConsent>> getUserConsents(@PathVariable String tenantId, @PathVariable String userId) {
        return ResponseEntity.ok(gdprComplianceService.getUserConsents(tenantId, userId));
    }

    @GetMapping("/consents/{tenantId}/{userId}/{consentType}/check")
    public ResponseEntity<Boolean> checkConsent(@PathVariable String tenantId, @PathVariable String userId, @PathVariable String consentType) {
        boolean hasConsent = gdprComplianceService.hasConsent(tenantId, userId, consentType);
        return ResponseEntity.ok(hasConsent);
    }

    @PostMapping("/deletion-requests")
    public ResponseEntity<DataDeletionRequest> requestDataDeletion(
            @RequestParam String tenantId,
            @RequestParam String userId,
            @RequestParam String reason) {
        DataDeletionRequest request = gdprComplianceService.requestDataDeletion(tenantId, userId, reason);
        return ResponseEntity.ok(request);
    }

    @PostMapping("/account-deletion-requests")
    public ResponseEntity<DataDeletionRequest> requestAccountDeletion(
            @RequestParam String tenantId,
            @RequestParam String userId,
            @RequestParam String reason) {
        DataDeletionRequest request = gdprComplianceService.requestAccountDeletion(tenantId, userId, reason);
        return ResponseEntity.ok(request);
    }

    @GetMapping("/deletion-requests/pending")
    public ResponseEntity<List<DataDeletionRequest>> getPendingDeletionRequests() {
        return ResponseEntity.ok(gdprComplianceService.getPendingDeletionRequests());
    }

    @PutMapping("/deletion-requests/{id}/execute")
    public ResponseEntity<DataDeletionRequest> executeDeletionRequest(@PathVariable Long id) {
        DataDeletionRequest request = gdprComplianceService.executeDeletionRequest(id);
        return ResponseEntity.ok(request);
    }

    @GetMapping("/data-export/{tenantId}/{userId}")
    public ResponseEntity<Map<String, Object>> exportUserData(@PathVariable String tenantId, @PathVariable String userId) {
        Map<String, Object> userData = gdprComplianceService.exportUserData(tenantId, userId);
        return ResponseEntity.ok(userData);
    }

    @GetMapping("/privacy-policy")
    public ResponseEntity<String> getPrivacyPolicy() {
        String policy = """
            POLITIQUE DE CONFIDENTIALITE - ProfitAmbu

            1. COLLECTE DE DONNEES
            - Donnees d'utilisation (logins, actions)
            - Donnees metier (factures, trajets, profits)
            - Donnees techniques (IP, User-Agent)

            2. UTILISATION
            - Fournir le service SaaS
            - Analytics et amelioration du service
            - Conformite legale (CPAM, comptabilite)

            3. STOCKAGE & SECURITE
            - Donnees chiffrees en base
            - Audit logs complets (7 ans)
            - Backups journaliers

            4. DROITS UTILISATEUR
            - Droit d'acces (DSAR)
            - Droit de rectification
            - Droit a l'oubli (Right to Erasure)
            - Droit de portabilite
            - Droit d'opposition

            5. RETENTION DONNEES
            - Invoices: 10 ans (legal)
            - Audit logs: 7 ans (legal)
            - Donnees temporaires: 6 mois max

            6. CONTACT DPO
            - Email: dpo@profitambu.fr
            - Adresse: [Your address]

            Version: 1.0 (30 Mars 2026)
            """;
        return ResponseEntity.ok(policy);
    }

    @GetMapping("/data-processing-agreement")
    public ResponseEntity<String> getDataProcessingAgreement() {
        String dpa = """
            DATA PROCESSING AGREEMENT (DPA)
            Between: ProfitAmbu (Processor) and Client (Controller)

            DEFINED TERMS:
            - Personal Data: Information about identified/identifiable persons
            - Processing: Collection, use, storage of Personal Data
            - Processor: ProfitAmbu
            - Controller: Client (Tenant/Patron)

            SCOPE:
            - Processing: Invoices, Claims, User activity
            - Duration: Contract term + 30 days
            - Location: EU (GDPR compliant)

            PROCESSOR OBLIGATIONS:
            1. Process data only on Controller's instructions
            2. Ensure confidentiality of personnel
            3. Implement technical & organizational measures
            4. Only subcontract with written consent
            5. Assist with DSAR & deletion requests
            6. Provide audit certificates annually

            CONTROLLER OBLIGATIONS:
            1. Obtain necessary consents
            2. Respect applicable laws
            3. Inform DPO of breaches

            DATA SECURITY:
            - Encryption at rest (AES-256)
            - Encryption in transit (TLS 1.2+)
            - Access control (JWT + RBAC)
            - Audit logs (all access logged)
            - Annual security assessment

            Version: 1.0
            """;
        return ResponseEntity.ok(dpa);
    }

    private String getClientIp(HttpServletRequest request) {
        String clientIp = request.getHeader("X-Forwarded-For");
        if (clientIp == null || clientIp.isEmpty()) {
            clientIp = request.getRemoteAddr();
        }
        return clientIp;
    }
}
