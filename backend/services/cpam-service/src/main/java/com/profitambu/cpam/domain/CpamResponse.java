package com.profitambu.cpam.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "cpam_responses")
public class CpamResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long claimId;
    private Long invoiceId;
    private String responseType; // APPROVED, REJECTED, PARTIAL, PENDING_INFO
    private String reason;
    private String cpamRefNumber;
    private LocalDateTime receivedAt;
    private String details; // JSON with full response data

    // Constructors
    public CpamResponse() {}

    public CpamResponse(Long claimId, String responseType, String reason) {
        this.claimId = claimId;
        this.responseType = responseType;
        this.reason = reason;
        this.receivedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getClaimId() { return claimId; }
    public void setClaimId(Long claimId) { this.claimId = claimId; }

    public Long getInvoiceId() { return invoiceId; }
    public void setInvoiceId(Long invoiceId) { this.invoiceId = invoiceId; }

    public String getResponseType() { return responseType; }
    public void setResponseType(String responseType) { this.responseType = responseType; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getCpamRefNumber() { return cpamRefNumber; }
    public void setCpamRefNumber(String cpamRefNumber) { this.cpamRefNumber = cpamRefNumber; }

    public LocalDateTime getReceivedAt() { return receivedAt; }
    public void setReceivedAt(LocalDateTime receivedAt) { this.receivedAt = receivedAt; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
}