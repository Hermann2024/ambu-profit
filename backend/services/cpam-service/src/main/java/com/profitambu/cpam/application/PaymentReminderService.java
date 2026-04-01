package com.profitambu.cpam.application;

import com.profitambu.cpam.domain.PaymentReminder;
import com.profitambu.cpam.persistence.PaymentReminderRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PaymentReminderService {

    private final PaymentReminderRepository paymentReminderRepository;

    public PaymentReminderService(PaymentReminderRepository paymentReminderRepository) {
        this.paymentReminderRepository = paymentReminderRepository;
    }

    public PaymentReminder scheduleReminder(Long invoiceId, Integer daysAfterDue, String reminderType) {
        PaymentReminder reminder = new PaymentReminder(invoiceId, daysAfterDue, reminderType);
        reminder.setScheduledAt(LocalDateTime.now().plusDays(daysAfterDue));
        reminder.setMessage("Rappel de paiement pour facture " + invoiceId + " - " + daysAfterDue + " jours après échéance");
        return paymentReminderRepository.save(reminder);
    }

    public Optional<PaymentReminder> getReminder(Long id) {
        return paymentReminderRepository.findById(id);
    }

    public List<PaymentReminder> getRemindersByInvoice(Long invoiceId) {
        return paymentReminderRepository.findByInvoiceId(invoiceId);
    }

    public List<PaymentReminder> getPendingReminders() {
        return paymentReminderRepository.findByStatus("PENDING");
    }

    public PaymentReminder sendReminder(Long id) {
        Optional<PaymentReminder> optionalReminder = paymentReminderRepository.findById(id);
        if (optionalReminder.isPresent()) {
            PaymentReminder reminder = optionalReminder.get();
            reminder.setStatus("SENT");
            reminder.setSentAt(LocalDateTime.now());
            return paymentReminderRepository.save(reminder);
        }
        throw new RuntimeException("Reminder not found");
    }

    public PaymentReminder markReminderFailed(Long id, String failureReason) {
        Optional<PaymentReminder> optionalReminder = paymentReminderRepository.findById(id);
        if (optionalReminder.isPresent()) {
            PaymentReminder reminder = optionalReminder.get();
            reminder.setStatus("FAILED");
            reminder.setMessage(failureReason);
            return paymentReminderRepository.save(reminder);
        }
        throw new RuntimeException("Reminder not found");
    }

    public void deleteReminder(Long id) {
        paymentReminderRepository.deleteById(id);
    }
}