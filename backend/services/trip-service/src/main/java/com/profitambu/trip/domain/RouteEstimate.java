package com.profitambu.trip.domain;

import java.math.BigDecimal;

public record RouteEstimate(
        double pickupDistanceKm,
        double tripDistanceKm,
        double totalDistanceKm,
        double etaMinutes,
        String provider,
        BigDecimal estimatedFuelCost,
        BigDecimal estimatedLaborCost,
        BigDecimal estimatedProfit
) {
}
