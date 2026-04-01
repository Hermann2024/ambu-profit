package com.profitambu.cpam.web;

import com.profitambu.cpam.application.*;
import com.profitambu.cpam.domain.*;
import com.profitambu.cpam.security.RequiredPlan;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/cpam/advanced")
public class AdvancedFeaturesController {

    private final AuditLogService auditLogService;
    private final NotificationService notificationService;
    private final CpamResponseService cpamResponseService;
    private final AccountingExportService accountingExportService;
    private final MarginPredictionService marginPredictionService;
    private final AgencyBenchmarkService agencyBenchmarkService;

    public AdvancedFeaturesController(AuditLogService auditLogService, NotificationService notificationService,
                                     CpamResponseService cpamResponseService, AccountingExportService accountingExportService,
                                     MarginPredictionService marginPredictionService, AgencyBenchmarkService agencyBenchmarkService) {
        this.auditLogService = auditLogService;
        this.notificationService = notificationService;
        this.cpamResponseService = cpamResponseService;
        this.accountingExportService = accountingExportService;
        this.marginPredictionService = marginPredictionService;
        this.agencyBenchmarkService = agencyBenchmarkService;
    }

    // ===== AUDIT LOGS =====
    @GetMapping("/audit-logs/{tenantId}")
    public ResponseEntity<List<AuditLog>> getAuditLogs(@PathVariable String tenantId) {
        return ResponseEntity.ok(auditLogService.getAuditLogsByTenant(tenantId));
    }

    @PostMapping("/audit-logs")
    public ResponseEntity<AuditLog> logAction(@RequestParam String userId, @RequestParam String tenantId,
                                             @RequestParam String action, @RequestParam String entityType,
                                             @RequestParam Long entityId) {
        return ResponseEntity.ok(auditLogService.logAction(userId, tenantId, action, entityType, entityId));
    }

    // ===== NOTIFICATIONS (Available in all plans but SMS only in PREMIUM) =====
    @PostMapping("/notifications")
    public ResponseEntity<Notification> createNotification(@RequestParam String tenantId, @RequestParam String type,
                                                          @RequestParam String subject, @RequestParam String message) {
        // Block SMS for non-PREMIUM plans
        if ("SMS".equals(type)) {
            // This is checked by interceptor, but also validate here
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(notificationService.createNotification(tenantId, type, subject, message));
    }

    @GetMapping("/notifications/pending")
    public ResponseEntity<List<Notification>> getPendingNotifications() {
        return ResponseEntity.ok(notificationService.getPendingNotifications());
    }

    @PutMapping("/notifications/{id}/send")
    public ResponseEntity<Notification> sendNotification(@PathVariable Long id) {
        return ResponseEntity.ok(notificationService.sendNotification(id));
    }

    // ===== CPAM RESPONSES =====
    @PostMapping("/cpam-responses")
    public ResponseEntity<CpamResponse> recordCpamResponse(@RequestParam Long claimId, @RequestParam String responseType,
                                                         @RequestParam String reason, @RequestParam String cpamRefNumber) {
        return ResponseEntity.ok(cpamResponseService.recordCpamResponse(claimId, responseType, reason, cpamRefNumber));
    }

    @GetMapping("/cpam-responses/claim/{claimId}")
    public ResponseEntity<CpamResponse> getResponseByClaimId(@PathVariable Long claimId) {
        return cpamResponseService.getResponseByClaimId(claimId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ===== ACCOUNTING EXPORTS =====
    @PostMapping("/accounting-exports")
    public ResponseEntity<AccountingExport> createExport(@RequestParam String tenantId, @RequestParam String exportType) {
        return ResponseEntity.ok(accountingExportService.createExport(tenantId, exportType));
    }

    @GetMapping("/accounting-exports/{tenantId}")
    public ResponseEntity<List<AccountingExport>> getExports(@PathVariable String tenantId) {
        return ResponseEntity.ok(accountingExportService.getExportsByTenant(tenantId));
    }

    @PutMapping("/accounting-exports/{id}/send")
    public ResponseEntity<AccountingExport> sendExport(@PathVariable Long id) {
        return ResponseEntity.ok(accountingExportService.sendExport(id));
    }

    // ===== MARGIN PREDICTIONS =====
    @PostMapping("/predictions/{tenantId}")
    @RequiredPlan(plans = {"STANDARD", "PREMIUM"}, feature = "Margin Predictions")
    public ResponseEntity<MarginPrediction> predictMargin(@PathVariable String tenantId) {
        return ResponseEntity.ok(marginPredictionService.predictMargin(tenantId, LocalDateTime.now().plusDays(30)));
    }

    @GetMapping("/predictions/{tenantId}")
    @RequiredPlan(plans = {"STANDARD", "PREMIUM"}, feature = "Margin Predictions")
    public ResponseEntity<List<MarginPrediction>> getPredictions(@PathVariable String tenantId) {
        return ResponseEntity.ok(marginPredictionService.getPredictionsByTenant(tenantId));
    }

    @GetMapping("/predictions/{tenantId}/latest")
    @RequiredPlan(plans = {"STANDARD", "PREMIUM"}, feature = "Margin Predictions")
    public ResponseEntity<MarginPrediction> getLatestPrediction(@PathVariable String tenantId) {
        var prediction = marginPredictionService.getLatestPrediction(tenantId);
        return prediction != null ? ResponseEntity.ok(prediction) : ResponseEntity.notFound().build();
    }

    // ===== BENCHMARKING =====
    @PostMapping("/benchmarks/{tenantId}")
    public ResponseEntity<AgencyBenchmark> createBenchmark(@PathVariable String tenantId, @RequestParam String agencyName) {
        return ResponseEntity.ok(agencyBenchmarkService.createBenchmark(tenantId, agencyName));
    }

    @GetMapping("/benchmarks")
    public ResponseEntity<List<AgencyBenchmark>> getAllBenchmarks() {
        return ResponseEntity.ok(agencyBenchmarkService.getAllBenchmarks());
    }

    @GetMapping("/benchmarks/{tenantId}/compare")
    public ResponseEntity<AgencyBenchmark> compareBenchmark(@PathVariable String tenantId) {
        var benchmark = agencyBenchmarkService.compareToBenchmark(tenantId);
        return benchmark != null ? ResponseEntity.ok(benchmark) : ResponseEntity.notFound().build();
    }
}
