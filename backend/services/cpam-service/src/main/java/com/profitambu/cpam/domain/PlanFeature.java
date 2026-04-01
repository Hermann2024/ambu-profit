package com.profitambu.cpam.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "plan_features")
public class PlanFeature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String planCode; // BASIC, STANDARD, PREMIUM
    private Boolean invoiceTracking; // Suivi en temps réel
    private Boolean autoReminders; // Rappels automatiques
    private Boolean reminderAt14Days;
    private Boolean reminderAt30Days;
    private Boolean reminderAt45Days;
    private Boolean creditNotes; // Gestion des avoirs
    private Boolean multilingualReminders; // Rappels multilingues
    private Boolean smsReminders; // Rappels par SMS
    private Boolean emailReminders; // Rappels par email
    private Boolean webhooks; // Intégrations webhooks
    private Boolean apiAccess; // Accès API
    private Boolean customInvoicing; // Facturation personnalisée
    private Boolean bulkOperations; // Opérations en masse
    private Integer maxDocuments; // Documents par facture
    private Integer maxRemindersPerInvoice; // Rappels par facture

    // Constructors
    public PlanFeature() {}

    public PlanFeature(String planCode) {
        this.planCode = planCode;
        // Defaults
        this.invoiceTracking = false;
        this.autoReminders = false;
        this.creditNotes = false;
        this.multilingualReminders = false;
        this.smsReminders = false;
        this.emailReminders = true;
        this.webhooks = false;
        this.apiAccess = true;
        this.customInvoicing = false;
        this.bulkOperations = false;
        this.maxDocuments = 5;
        this.maxRemindersPerInvoice = 1;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPlanCode() { return planCode; }
    public void setPlanCode(String planCode) { this.planCode = planCode; }

    public Boolean getInvoiceTracking() { return invoiceTracking; }
    public void setInvoiceTracking(Boolean invoiceTracking) { this.invoiceTracking = invoiceTracking; }

    public Boolean getAutoReminders() { return autoReminders; }
    public void setAutoReminders(Boolean autoReminders) { this.autoReminders = autoReminders; }

    public Boolean getReminderAt14Days() { return reminderAt14Days; }
    public void setReminderAt14Days(Boolean reminderAt14Days) { this.reminderAt14Days = reminderAt14Days; }

    public Boolean getReminderAt30Days() { return reminderAt30Days; }
    public void setReminderAt30Days(Boolean reminderAt30Days) { this.reminderAt30Days = reminderAt30Days; }

    public Boolean getReminderAt45Days() { return reminderAt45Days; }
    public void setReminderAt45Days(Boolean reminderAt45Days) { this.reminderAt45Days = reminderAt45Days; }

    public Boolean getCreditNotes() { return creditNotes; }
    public void setCreditNotes(Boolean creditNotes) { this.creditNotes = creditNotes; }

    public Boolean getMultilingualReminders() { return multilingualReminders; }
    public void setMultilingualReminders(Boolean multilingualReminders) { this.multilingualReminders = multilingualReminders; }

    public Boolean getSmsReminders() { return smsReminders; }
    public void setSmsReminders(Boolean smsReminders) { this.smsReminders = smsReminders; }

    public Boolean getEmailReminders() { return emailReminders; }
    public void setEmailReminders(Boolean emailReminders) { this.emailReminders = emailReminders; }

    public Boolean getWebhooks() { return webhooks; }
    public void setWebhooks(Boolean webhooks) { this.webhooks = webhooks; }

    public Boolean getApiAccess() { return apiAccess; }
    public void setApiAccess(Boolean apiAccess) { this.apiAccess = apiAccess; }

    public Boolean getCustomInvoicing() { return customInvoicing; }
    public void setCustomInvoicing(Boolean customInvoicing) { this.customInvoicing = customInvoicing; }

    public Boolean getBulkOperations() { return bulkOperations; }
    public void setBulkOperations(Boolean bulkOperations) { this.bulkOperations = bulkOperations; }

    public Integer getMaxDocuments() { return maxDocuments; }
    public void setMaxDocuments(Integer maxDocuments) { this.maxDocuments = maxDocuments; }

    public Integer getMaxRemindersPerInvoice() { return maxRemindersPerInvoice; }
    public void setMaxRemindersPerInvoice(Integer maxRemindersPerInvoice) { this.maxRemindersPerInvoice = maxRemindersPerInvoice; }
}