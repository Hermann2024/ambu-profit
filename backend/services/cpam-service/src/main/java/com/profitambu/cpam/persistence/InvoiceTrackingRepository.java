package com.profitambu.cpam.persistence;

import com.profitambu.cpam.domain.InvoiceTracking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InvoiceTrackingRepository extends JpaRepository<InvoiceTracking, Long> {
    Optional<InvoiceTracking> findByInvoiceId(Long invoiceId);
    
    @Query("SELECT it FROM InvoiceTracking it WHERE it.status = 'OVERDUE' OR it.status = 'PARTIALLY_PAID'")
    List<InvoiceTracking> findOverdueOrPartiallyPaid();
}