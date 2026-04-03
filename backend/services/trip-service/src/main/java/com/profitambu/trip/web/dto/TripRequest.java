package com.profitambu.trip.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TripRequest(
        @NotBlank String tenantId,
        @NotBlank String ambulanceId,
        @NotBlank String employeeId,
        @NotNull BigDecimal revenue,
        @NotNull BigDecimal distanceKm,
        @NotNull BigDecimal durationMinutes,
        @NotNull BigDecimal fuelCostPerKm,
        @NotNull BigDecimal hourlyLaborCost,
        @NotNull BigDecimal variableCost
) {
}
