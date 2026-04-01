package com.profitambu.cpam.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "margin_predictions")
public class MarginPrediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String tenantId;
    private LocalDateTime predictedDate;
    private BigDecimal predictedMargin;
    private BigDecimal predictedRevenue;
    private Double confidenceScore; // 0-100
    private String trend; // UP, DOWN, STABLE
    private String riskLevel; // LOW, MEDIUM, HIGH
    private String recommendation;
    private LocalDateTime createdAt;

    // Constructors
    public MarginPrediction() {}

    public MarginPrediction(String tenantId, LocalDateTime predictedDate) {
        this.tenantId = tenantId;
        this.predictedDate = predictedDate;
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public LocalDateTime getPredictedDate() { return predictedDate; }
    public void setPredictedDate(LocalDateTime predictedDate) { this.predictedDate = predictedDate; }

    public BigDecimal getPredictedMargin() { return predictedMargin; }
    public void setPredictedMargin(BigDecimal predictedMargin) { this.predictedMargin = predictedMargin; }

    public BigDecimal getPredictedRevenue() { return predictedRevenue; }
    public void setPredictedRevenue(BigDecimal predictedRevenue) { this.predictedRevenue = predictedRevenue; }

    public Double getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(Double confidenceScore) { this.confidenceScore = confidenceScore; }

    public String getTrend() { return trend; }
    public void setTrend(String trend) { this.trend = trend; }

    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }

    public String getRecommendation() { return recommendation; }
    public void setRecommendation(String recommendation) { this.recommendation = recommendation; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}