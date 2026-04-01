package com.profitambu.cpam.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "agency_benchmarks")
public class AgencyBenchmark {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String tenantId;
    private String agencyName;
    private Integer tripCount;
    private BigDecimal totalRevenue;
    private BigDecimal totalProfit;
    private Double marginRate;
    private Double utilizationRate;
    private Double avgTripProfit;
    private String performanceRank; // TOP_10, TOP_25, AVERAGE, BELOW_AVERAGE
    private Boolean isAnonymized;

    // Constructors
    public AgencyBenchmark() {}

    public AgencyBenchmark(String tenantId, String agencyName) {
        this.tenantId = tenantId;
        this.agencyName = agencyName;
        this.isAnonymized = true;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public String getAgencyName() { return agencyName; }
    public void setAgencyName(String agencyName) { this.agencyName = agencyName; }

    public Integer getTripCount() { return tripCount; }
    public void setTripCount(Integer tripCount) { this.tripCount = tripCount; }

    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }

    public BigDecimal getTotalProfit() { return totalProfit; }
    public void setTotalProfit(BigDecimal totalProfit) { this.totalProfit = totalProfit; }

    public Double getMarginRate() { return marginRate; }
    public void setMarginRate(Double marginRate) { this.marginRate = marginRate; }

    public Double getUtilizationRate() { return utilizationRate; }
    public void setUtilizationRate(Double utilizationRate) { this.utilizationRate = utilizationRate; }

    public Double getAvgTripProfit() { return avgTripProfit; }
    public void setAvgTripProfit(Double avgTripProfit) { this.avgTripProfit = avgTripProfit; }

    public String getPerformanceRank() { return performanceRank; }
    public void setPerformanceRank(String performanceRank) { this.performanceRank = performanceRank; }

    public Boolean getIsAnonymized() { return isAnonymized; }
    public void setIsAnonymized(Boolean isAnonymized) { this.isAnonymized = isAnonymized; }
}