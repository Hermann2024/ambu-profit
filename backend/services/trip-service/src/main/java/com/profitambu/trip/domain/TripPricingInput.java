package com.profitambu.trip.domain;

import java.math.BigDecimal;

public record TripPricingInput(
        BigDecimal revenue,
        BigDecimal distanceKm,
        BigDecimal durationMinutes,
        BigDecimal fuelCostPerKm,
        BigDecimal hourlyLaborCost,
        BigDecimal variableCost
) {
}
