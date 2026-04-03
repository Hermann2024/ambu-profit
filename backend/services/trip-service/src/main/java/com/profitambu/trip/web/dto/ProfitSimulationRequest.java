package com.profitambu.trip.web.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ProfitSimulationRequest(
        @NotNull BigDecimal expectedRevenue,
        @NotNull BigDecimal estimatedDistanceKm,
        @NotNull BigDecimal estimatedDurationMinutes,
        @NotNull BigDecimal fuelCostPerKm,
        @NotNull BigDecimal hourlyLaborCost,
        @NotNull BigDecimal variableCost
) {
}
