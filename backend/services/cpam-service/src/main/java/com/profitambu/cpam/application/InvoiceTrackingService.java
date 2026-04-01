package com.profitambu.cpam.application;

import com.profitambu.cpam.domain.InvoiceTracking;
import com.profitambu.cpam.persistence.InvoiceTrackingRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class InvoiceTrackingService {

    private final InvoiceTrackingRepository invoiceTrackingRepository;

    public InvoiceTrackingService(InvoiceTrackingRepository invoiceTrackingRepository) {
        this.invoiceTrackingRepository = invoiceTrackingRepository;
    }

    public InvoiceTracking createTracking(Long invoiceId) {
        InvoiceTracking tracking = new InvoiceTracking(invoiceId);
        return invoiceTrackingRepository.save(tracking);
    }

    public Optional<InvoiceTracking> getTracking(Long invoiceId) {
        return invoiceTrackingRepository.findByInvoiceId(invoiceId);
    }

    public InvoiceTracking markAsSent(Long invoiceId) {
        Optional<InvoiceTracking> optionalTracking = invoiceTrackingRepository.findByInvoiceId(invoiceId);
        if (optionalTracking.isPresent()) {
            InvoiceTracking tracking = optionalTracking.get();
            tracking.setStatus("SENT");
            tracking.setSentAt(LocalDateTime.now());
            tracking.setDaysSinceSent(0);
            return invoiceTrackingRepository.save(tracking);
        }
        throw new RuntimeException("Tracking not found");
    }

    public InvoiceTracking markAsViewed(Long invoiceId) {
        Optional<InvoiceTracking> optionalTracking = invoiceTrackingRepository.findByInvoiceId(invoiceId);
        if (optionalTracking.isPresent()) {
            InvoiceTracking tracking = optionalTracking.get();
            tracking.setStatus("VIEWED");
            tracking.setViewedAt(LocalDateTime.now());
            return invoiceTrackingRepository.save(tracking);
        }
        throw new RuntimeException("Tracking not found");
    }

    public InvoiceTracking markAsPaid(Long invoiceId) {
        Optional<InvoiceTracking> optionalTracking = invoiceTrackingRepository.findByInvoiceId(invoiceId);
        if (optionalTracking.isPresent()) {
            InvoiceTracking tracking = optionalTracking.get();
            tracking.setStatus("PAID");
            tracking.setPaidAt(LocalDateTime.now());
            tracking.setDaysOverdue(0);
            return invoiceTrackingRepository.save(tracking);
        }
        throw new RuntimeException("Tracking not found");
    }

    public InvoiceTracking markAsOverdue(Long invoiceId, Integer daysOverdue) {
        Optional<InvoiceTracking> optionalTracking = invoiceTrackingRepository.findByInvoiceId(invoiceId);
        if (optionalTracking.isPresent()) {
            InvoiceTracking tracking = optionalTracking.get();
            tracking.setStatus("OVERDUE");
            tracking.setDaysOverdue(daysOverdue);
            return invoiceTrackingRepository.save(tracking);
        }
        throw new RuntimeException("Tracking not found");
    }

    public List<InvoiceTracking> getOverdueInvoices() {
        return invoiceTrackingRepository.findOverdueOrPartiallyPaid();
    }
}