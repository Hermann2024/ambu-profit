package com.profitambu.cpam.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "billing_options")
public class BillingOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String tenantId;
    private String billingMode; // SINGLE_INVOICE, PER_TRIP, MONTHLY
    private Integer paymentDays; // Days until payment due
    private String paymentMethod; // BANK_TRANSFER, CHECK, DIRECT_DEBIT
    private Boolean includeVAT;
    private Double vatRate;
    private Boolean autoSendToLCpam; // Auto send to CPAM
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public BillingOption() {}

    public BillingOption(String tenantId, String billingMode, Integer paymentDays, String paymentMethod) {
        this.tenantId = tenantId;
        this.billingMode = billingMode;
        this.paymentDays = paymentDays;
        this.paymentMethod = paymentMethod;
        this.includeVAT = false;
        this.vatRate = 20.0;
        this.autoSendToLCpam = false;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public String getBillingMode() { return billingMode; }
    public void setBillingMode(String billingMode) { this.billingMode = billingMode; }

    public Integer getPaymentDays() { return paymentDays; }
    public void setPaymentDays(Integer paymentDays) { this.paymentDays = paymentDays; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public Boolean getIncludeVAT() { return includeVAT; }
    public void setIncludeVAT(Boolean includeVAT) { this.includeVAT = includeVAT; }

    public Double getVatRate() { return vatRate; }
    public void setVatRate(Double vatRate) { this.vatRate = vatRate; }

    public Boolean getAutoSendToLCpam() { return autoSendToLCpam; }
    public void setAutoSendToLCpam(Boolean autoSendToLCpam) { this.autoSendToLCpam = autoSendToLCpam; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}