package com.profitambu.trip.web.dto;

import java.math.BigDecimal;

public record DispatchEvaluationRequest(
        String tenantId,
        double pickupLatitude,
        double pickupLongitude,
        double dropoffLatitude,
        double dropoffLongitude,
        BigDecimal expectedRevenue,
        BigDecimal fuelCostPerKm,
        BigDecimal hourlyLaborCost,
        BigDecimal variableCost
) {
}
