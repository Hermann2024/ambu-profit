package com.profitambu.trip.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class TripProfitCalculator {

    public TripProfitBreakdown calculate(TripPricingInput input) {
        BigDecimal fuelCost = input.distanceKm().multiply(input.fuelCostPerKm()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal laborCost = input.durationMinutes()
                .divide(new BigDecimal("60"), 2, RoundingMode.HALF_UP)
                .multiply(input.hourlyLaborCost())
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal profit = input.revenue()
                .subtract(fuelCost)
                .subtract(laborCost)
                .subtract(input.variableCost())
                .setScale(2, RoundingMode.HALF_UP);
        return new TripProfitBreakdown(input.revenue(), fuelCost, laborCost, input.variableCost(), profit);
    }
}
