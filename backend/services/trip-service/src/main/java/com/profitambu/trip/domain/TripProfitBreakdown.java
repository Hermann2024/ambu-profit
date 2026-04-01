package com.profitambu.trip.domain;

import java.math.BigDecimal;

public record TripProfitBreakdown(
        BigDecimal revenue,
        BigDecimal fuelCost,
        BigDecimal laborCost,
        BigDecimal variableCost,
        BigDecimal profit
) {
}
