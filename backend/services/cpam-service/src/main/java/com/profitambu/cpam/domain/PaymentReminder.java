package com.profitambu.cpam.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment_reminders")
public class PaymentReminder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long invoiceId;
    private Integer daysAfterDue; // 14, 30, 45
    private String reminderType; // EMAIL, SMS, BOTH
    private String status; // PENDING, SENT, FAILED
    private LocalDateTime scheduledAt;
    private LocalDateTime sentAt;
    private String message;

    // Constructors
    public PaymentReminder() {}

    public PaymentReminder(Long invoiceId, Integer daysAfterDue, String reminderType) {
        this.invoiceId = invoiceId;
        this.daysAfterDue = daysAfterDue;
        this.reminderType = reminderType;
        this.status = "PENDING";
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getInvoiceId() { return invoiceId; }
    public void setInvoiceId(Long invoiceId) { this.invoiceId = invoiceId; }

    public Integer getDaysAfterDue() { return daysAfterDue; }
    public void setDaysAfterDue(Integer daysAfterDue) { this.daysAfterDue = daysAfterDue; }

    public String getReminderType() { return reminderType; }
    public void setReminderType(String reminderType) { this.reminderType = reminderType; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(LocalDateTime scheduledAt) { this.scheduledAt = scheduledAt; }

    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}