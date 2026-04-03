package com.profitambu.user.persistence;

import com.profitambu.user.domain.OpportunityStage;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "crm_opportunities")
public class OpportunityEntity {

    @Id
    private String id;

    @Column(nullable = false)
    private String tenantId;

    @Column(nullable = false)
    private String prescriberId;

    @Column(nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OpportunityStage stage;

    @Column(nullable = false)
    private int probability;

    @Column(nullable = false)
    private String ownerName;

    @Column(nullable = false)
    private String nextStep;

    @Column(nullable = false)
    private LocalDate closeTargetDate;

    @Column(nullable = false)
    private double estimatedMonthlyRevenue;

    @Column(nullable = false)
    private Instant updatedAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
    public String getPrescriberId() { return prescriberId; }
    public void setPrescriberId(String prescriberId) { this.prescriberId = prescriberId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public OpportunityStage getStage() { return stage; }
    public void setStage(OpportunityStage stage) { this.stage = stage; }
    public int getProbability() { return probability; }
    public void setProbability(int probability) { this.probability = probability; }
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public String getNextStep() { return nextStep; }
    public void setNextStep(String nextStep) { this.nextStep = nextStep; }
    public LocalDate getCloseTargetDate() { return closeTargetDate; }
    public void setCloseTargetDate(LocalDate closeTargetDate) { this.closeTargetDate = closeTargetDate; }
    public double getEstimatedMonthlyRevenue() { return estimatedMonthlyRevenue; }
    public void setEstimatedMonthlyRevenue(double estimatedMonthlyRevenue) { this.estimatedMonthlyRevenue = estimatedMonthlyRevenue; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
