package com.profitambu.cpam.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "data_deletion_requests")
public class DataDeletionRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String tenantId;
    private String userId;
    private String requestType; // RIGHT_TO_ERASURE, ACCOUNT_DELETION
    private String status; // PENDING, IN_PROGRESS, COMPLETED, FAILED
    private LocalDateTime requestedAt;
    private LocalDateTime completedAt;
    private String reason;
    private String details; // JSON with what data will be deleted

    // Constructors
    public DataDeletionRequest() {}

    public DataDeletionRequest(String tenantId, String userId, String requestType) {
        this.tenantId = tenantId;
        this.userId = userId;
        this.requestType = requestType;
        this.status = "PENDING";
        this.requestedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getRequestType() { return requestType; }
    public void setRequestType(String requestType) { this.requestType = requestType; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getRequestedAt() { return requestedAt; }
    public void setRequestedAt(LocalDateTime requestedAt) { this.requestedAt = requestedAt; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
}