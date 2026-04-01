package com.profitambu.trip.application;

import com.profitambu.trip.domain.TripPricingInput;
import com.profitambu.trip.domain.TripProfitBreakdown;
import com.profitambu.trip.domain.TripProfitCalculator;
import com.profitambu.trip.web.dto.ProfitSimulationRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

@Service
public class ProfitSimulationService {

    private final TripProfitCalculator calculator = new TripProfitCalculator();

    public Map<String, Object> simulate(ProfitSimulationRequest request) {
        TripProfitBreakdown breakdown = calculator.calculate(new TripPricingInput(
                request.expectedRevenue(),
                request.estimatedDistanceKm(),
                request.estimatedDurationMinutes(),
                request.fuelCostPerKm(),
                request.hourlyLaborCost(),
                request.variableCost()
        ));

        BigDecimal marginRate = breakdown.profit()
                .divide(request.expectedRevenue().max(new BigDecimal("1")), 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
                .setScale(1, RoundingMode.HALF_UP);

        String decision = breakdown.profit().compareTo(BigDecimal.ZERO) <= 0
                ? "REFUSER_OU_RENEGOCIER"
                : marginRate.compareTo(new BigDecimal("18")) < 0
                ? "SURVEILLER"
                : "ACCEPTER";

        return Map.of(
                "decision", decision,
                "marginRate", marginRate,
                "profit", breakdown.profit(),
                "breakdown", breakdown
        );
    }
}
