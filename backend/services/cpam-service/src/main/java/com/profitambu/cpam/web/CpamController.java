package com.profitambu.cpam.web;

import com.profitambu.cpam.application.*;
import com.profitambu.cpam.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/cpam")
public class CpamController {

    private final ClaimService claimService;
    private final InvoiceService invoiceService;
    private final DocumentService documentService;
    private final BillingOptionService billingOptionService;
    private final InvoiceTrackingService invoiceTrackingService;
    private final CreditNoteService creditNoteService;
    private final PaymentReminderService paymentReminderService;

    public CpamController(ClaimService claimService, InvoiceService invoiceService, DocumentService documentService,
                         BillingOptionService billingOptionService, InvoiceTrackingService invoiceTrackingService,
                         CreditNoteService creditNoteService, PaymentReminderService paymentReminderService) {
        this.claimService = claimService;
        this.invoiceService = invoiceService;
        this.documentService = documentService;
        this.billingOptionService = billingOptionService;
        this.invoiceTrackingService = invoiceTrackingService;
        this.creditNoteService = creditNoteService;
        this.paymentReminderService = paymentReminderService;
    }

    @GetMapping("/status")
    public String getStatus() {
        return "CPAM service is running";
    }

    @PostMapping("/claims")
    public ResponseEntity<Claim> submitClaim(@RequestParam String tripId,
                                             @RequestParam String patientId,
                                             @RequestParam BigDecimal amount) {
        Claim claim = claimService.submitClaim(tripId, patientId, amount);
        return ResponseEntity.ok(claim);
    }

    @GetMapping("/claims")
    public ResponseEntity<List<Claim>> getAllClaims() {
        List<Claim> claims = claimService.getAllClaims();
        return ResponseEntity.ok(claims);
    }

    @GetMapping("/claims/{id}")
    public ResponseEntity<Claim> getClaim(@PathVariable Long id) {
        return claimService.getClaim(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/claims/{id}/status")
    public ResponseEntity<Claim> updateClaimStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            Claim claim = claimService.updateClaimStatus(id, status);
            return ResponseEntity.ok(claim);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/claims/{id}/send")
    public ResponseEntity<String> sendToCpam(@PathVariable Long id) {
        String result = claimService.sendToCpam(id);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/invoices")
    public ResponseEntity<Invoice> createInvoice(@RequestParam String claimId,
                                                 @RequestParam BigDecimal amount) {
        Invoice invoice = invoiceService.createInvoice(claimId, amount);
        return ResponseEntity.ok(invoice);
    }

    @GetMapping("/invoices")
    public ResponseEntity<List<Invoice>> getAllInvoices() {
        List<Invoice> invoices = invoiceService.getAllInvoices();
        return ResponseEntity.ok(invoices);
    }

    @GetMapping("/invoices/{id}")
    public ResponseEntity<Invoice> getInvoice(@PathVariable Long id) {
        return invoiceService.getInvoice(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/invoices/{id}/send")
    public ResponseEntity<Invoice> sendInvoice(@PathVariable Long id) {
        try {
            Invoice invoice = invoiceService.sendInvoice(id);
            return ResponseEntity.ok(invoice);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/invoices/{id}/communicate")
    public ResponseEntity<String> communicateWithCpam(@PathVariable Long id) {
        String result = invoiceService.communicateWithCpam(id);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/documents")
    public ResponseEntity<Document> uploadDocument(@RequestParam Long invoiceId, @RequestParam MultipartFile file) {
        try {
            Document document = documentService.uploadDocument(invoiceId, file);
            return ResponseEntity.ok(document);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/documents/invoice/{invoiceId}")
    public ResponseEntity<List<Document>> getDocumentsByInvoice(@PathVariable Long invoiceId) {
        List<Document> documents = documentService.getDocumentsByInvoice(invoiceId);
        return ResponseEntity.ok(documents);
    }

    @GetMapping("/documents/{id}")
    public ResponseEntity<Document> getDocument(@PathVariable Long id) {
        return documentService.getDocument(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/documents/{id}")
    public ResponseEntity<Void> deleteDocument(@PathVariable Long id) {
        documentService.deleteDocument(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/billing-options")
    public ResponseEntity<BillingOption> createOrUpdateBillingOption(
            @RequestParam String tenantId,
            @RequestParam String billingMode,
            @RequestParam Integer paymentDays,
            @RequestParam String paymentMethod,
            @RequestParam(defaultValue = "false") Boolean includeVAT,
            @RequestParam(defaultValue = "20.0") Double vatRate,
            @RequestParam(defaultValue = "false") Boolean autoSendToLCpam) {
        BillingOption option = billingOptionService.createOrUpdateBillingOption(
                tenantId, billingMode, paymentDays, paymentMethod, includeVAT, vatRate, autoSendToLCpam);
        return ResponseEntity.ok(option);
    }

    @GetMapping("/billing-options/{tenantId}")
    public ResponseEntity<BillingOption> getBillingOptionByTenantId(@PathVariable String tenantId) {
        return billingOptionService.getBillingOptionByTenantId(tenantId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/billing-options")
    public ResponseEntity<List<BillingOption>> getAllBillingOptions() {
        List<BillingOption> options = billingOptionService.getAllBillingOptions();
        return ResponseEntity.ok(options);
    }

    @DeleteMapping("/billing-options/{id}")
    public ResponseEntity<Void> deleteBillingOption(@PathVariable Long id) {
        billingOptionService.deleteBillingOption(id);
        return ResponseEntity.noContent().build();
    }

    // Invoice Tracking Endpoints
    @PostMapping("/tracking/{invoiceId}")
    public ResponseEntity<InvoiceTracking> createTracking(@PathVariable Long invoiceId) {
        InvoiceTracking tracking = invoiceTrackingService.createTracking(invoiceId);
        return ResponseEntity.ok(tracking);
    }

    @GetMapping("/tracking/{invoiceId}")
    public ResponseEntity<InvoiceTracking> getTracking(@PathVariable Long invoiceId) {
        return invoiceTrackingService.getTracking(invoiceId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/tracking/{invoiceId}/sent")
    public ResponseEntity<InvoiceTracking> markAsSent(@PathVariable Long invoiceId) {
        try {
            InvoiceTracking tracking = invoiceTrackingService.markAsSent(invoiceId);
            return ResponseEntity.ok(tracking);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/tracking/{invoiceId}/viewed")
    public ResponseEntity<InvoiceTracking> markAsViewed(@PathVariable Long invoiceId) {
        try {
            InvoiceTracking tracking = invoiceTrackingService.markAsViewed(invoiceId);
            return ResponseEntity.ok(tracking);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/tracking/{invoiceId}/paid")
    public ResponseEntity<InvoiceTracking> markAsPaid(@PathVariable Long invoiceId) {
        try {
            InvoiceTracking tracking = invoiceTrackingService.markAsPaid(invoiceId);
            return ResponseEntity.ok(tracking);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/tracking/{invoiceId}/overdue")
    public ResponseEntity<InvoiceTracking> markAsOverdue(@PathVariable Long invoiceId, @RequestParam Integer daysOverdue) {
        try {
            InvoiceTracking tracking = invoiceTrackingService.markAsOverdue(invoiceId, daysOverdue);
            return ResponseEntity.ok(tracking);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/tracking/overdue")
    public ResponseEntity<List<InvoiceTracking>> getOverdueInvoices() {
        List<InvoiceTracking> overdue = invoiceTrackingService.getOverdueInvoices();
        return ResponseEntity.ok(overdue);
    }

    // Credit Note Endpoints
    @PostMapping("/credit-notes")
    public ResponseEntity<CreditNote> createCreditNote(@RequestParam Long invoiceId, @RequestParam String reason, @RequestParam BigDecimal amount) {
        CreditNote creditNote = creditNoteService.createCreditNote(invoiceId, reason, amount);
        return ResponseEntity.ok(creditNote);
    }

    @GetMapping("/credit-notes/{id}")
    public ResponseEntity<CreditNote> getCreditNote(@PathVariable Long id) {
        return creditNoteService.getCreditNote(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/credit-notes/invoice/{invoiceId}")
    public ResponseEntity<List<CreditNote>> getCreditNotesByInvoice(@PathVariable Long invoiceId) {
        List<CreditNote> creditNotes = creditNoteService.getCreditNotesByInvoice(invoiceId);
        return ResponseEntity.ok(creditNotes);
    }

    @PutMapping("/credit-notes/{id}/issue")
    public ResponseEntity<CreditNote> issueCreditNote(@PathVariable Long id) {
        try {
            CreditNote creditNote = creditNoteService.issueCreditNote(id);
            return ResponseEntity.ok(creditNote);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/credit-notes/{id}/apply")
    public ResponseEntity<CreditNote> applyCreditNote(@PathVariable Long id) {
        try {
            CreditNote creditNote = creditNoteService.applyCreditNote(id);
            return ResponseEntity.ok(creditNote);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/credit-notes/{id}")
    public ResponseEntity<Void> deleteCreditNote(@PathVariable Long id) {
        creditNoteService.deleteCreditNote(id);
        return ResponseEntity.noContent().build();
    }

    // Payment Reminder Endpoints
    @PostMapping("/reminders")
    public ResponseEntity<PaymentReminder> scheduleReminder(@RequestParam Long invoiceId, @RequestParam Integer daysAfterDue, @RequestParam String reminderType) {
        PaymentReminder reminder = paymentReminderService.scheduleReminder(invoiceId, daysAfterDue, reminderType);
        return ResponseEntity.ok(reminder);
    }

    @GetMapping("/reminders/{id}")
    public ResponseEntity<PaymentReminder> getReminder(@PathVariable Long id) {
        return paymentReminderService.getReminder(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/reminders/invoice/{invoiceId}")
    public ResponseEntity<List<PaymentReminder>> getRemindersByInvoice(@PathVariable Long invoiceId) {
        List<PaymentReminder> reminders = paymentReminderService.getRemindersByInvoice(invoiceId);
        return ResponseEntity.ok(reminders);
    }

    @GetMapping("/reminders/pending")
    public ResponseEntity<List<PaymentReminder>> getPendingReminders() {
        List<PaymentReminder> reminders = paymentReminderService.getPendingReminders();
        return ResponseEntity.ok(reminders);
    }

    @PutMapping("/reminders/{id}/send")
    public ResponseEntity<PaymentReminder> sendReminder(@PathVariable Long id) {
        try {
            PaymentReminder reminder = paymentReminderService.sendReminder(id);
            return ResponseEntity.ok(reminder);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/reminders/{id}/failed")
    public ResponseEntity<PaymentReminder> markReminderFailed(@PathVariable Long id, @RequestParam String failureReason) {
        try {
            PaymentReminder reminder = paymentReminderService.markReminderFailed(id, failureReason);
            return ResponseEntity.ok(reminder);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/reminders/{id}")
    public ResponseEntity<Void> deleteReminder(@PathVariable Long id) {
        paymentReminderService.deleteReminder(id);
        return ResponseEntity.noContent().build();
    }
}