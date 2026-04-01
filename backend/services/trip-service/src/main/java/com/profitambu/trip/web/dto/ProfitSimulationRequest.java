package com.profitambu.trip.web.dto;

import java.math.BigDecimal;

public record ProfitSimulationRequest(
        BigDecimal expectedRevenue,
        BigDecimal estimatedDistanceKm,
        BigDecimal estimatedDurationMinutes,
        BigDecimal fuelCostPerKm,
        BigDecimal hourlyLaborCost,
        BigDecimal variableCost
) {
}
