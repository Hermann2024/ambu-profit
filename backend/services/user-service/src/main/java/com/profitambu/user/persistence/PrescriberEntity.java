package com.profitambu.user.persistence;

import com.profitambu.user.domain.PrescriberStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "prescribers")
public class PrescriberEntity {

    @Id
    private String id;

    @Column(nullable = false)
    private String tenantId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String type;

    @Column(nullable = false)
    private String zone;

    @Column(nullable = false)
    private String contactName;

    @Column(nullable = false)
    private String contactEmail;

    @Column(nullable = false)
    private String contactPhone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PrescriberStatus status;

    @Column(nullable = false)
    private String ownerName;

    @Column(nullable = false)
    private String nextAction;

    @Column(nullable = false)
    private Instant nextActionDueAt;

    @Column(nullable = false)
    private Instant lastContactAt;

    @Column(nullable = false)
    private double potentialMonthlyRevenue;

    @Column(nullable = false, length = 2000)
    private String notes;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getZone() { return zone; }
    public void setZone(String zone) { this.zone = zone; }
    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }
    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }
    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }
    public PrescriberStatus getStatus() { return status; }
    public void setStatus(PrescriberStatus status) { this.status = status; }
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public String getNextAction() { return nextAction; }
    public void setNextAction(String nextAction) { this.nextAction = nextAction; }
    public Instant getNextActionDueAt() { return nextActionDueAt; }
    public void setNextActionDueAt(Instant nextActionDueAt) { this.nextActionDueAt = nextActionDueAt; }
    public Instant getLastContactAt() { return lastContactAt; }
    public void setLastContactAt(Instant lastContactAt) { this.lastContactAt = lastContactAt; }
    public double getPotentialMonthlyRevenue() { return potentialMonthlyRevenue; }
    public void setPotentialMonthlyRevenue(double potentialMonthlyRevenue) { this.potentialMonthlyRevenue = potentialMonthlyRevenue; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
