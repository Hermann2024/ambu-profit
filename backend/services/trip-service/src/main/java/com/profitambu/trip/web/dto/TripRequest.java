package com.profitambu.trip.web.dto;

import java.math.BigDecimal;

public record TripRequest(
        String tenantId,
        String ambulanceId,
        String employeeId,
        BigDecimal revenue,
        BigDecimal distanceKm,
        BigDecimal durationMinutes,
        BigDecimal fuelCostPerKm,
        BigDecimal hourlyLaborCost,
        BigDecimal variableCost
) {
}
