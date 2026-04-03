package com.profitambu.trip.web.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record DispatchEvaluationRequest(
        String tenantId,
        double pickupLatitude,
        double pickupLongitude,
        double dropoffLatitude,
        double dropoffLongitude,
        @NotNull BigDecimal expectedRevenue,
        @NotNull BigDecimal fuelCostPerKm,
        @NotNull BigDecimal hourlyLaborCost,
        @NotNull BigDecimal variableCost
) {
}
