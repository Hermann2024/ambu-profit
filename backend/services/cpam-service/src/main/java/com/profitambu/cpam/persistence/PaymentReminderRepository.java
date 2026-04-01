package com.profitambu.cpam.persistence;

import com.profitambu.cpam.domain.PaymentReminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentReminderRepository extends JpaRepository<PaymentReminder, Long> {
    List<PaymentReminder> findByInvoiceId(Long invoiceId);
    List<PaymentReminder> findByStatus(String status);
}