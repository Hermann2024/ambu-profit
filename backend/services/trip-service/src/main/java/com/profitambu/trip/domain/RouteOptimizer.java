package com.profitambu.trip.domain;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class RouteOptimizer {

    private final RouteProvider routeProvider;

    public RouteOptimizer(RouteProvider routeProvider) {
        this.routeProvider = routeProvider;
    }

    public RouteEstimate estimate(
            double ambulanceLat,
            double ambulanceLon,
            double pickupLat,
            double pickupLon,
            double dropoffLat,
            double dropoffLon,
            BigDecimal expectedRevenue,
            BigDecimal fuelCostPerKm,
            BigDecimal hourlyLaborCost,
            BigDecimal variableCost
    ) {
        RouteMetrics pickupRoute = routeProvider.route(ambulanceLat, ambulanceLon, pickupLat, pickupLon);
        RouteMetrics tripRoute = routeProvider.route(pickupLat, pickupLon, dropoffLat, dropoffLon);
        double pickupDistance = pickupRoute.distanceKm();
        double tripDistance = tripRoute.distanceKm();
        double totalDistance = pickupDistance + tripDistance;
        double etaMinutes = pickupRoute.durationMinutes() + tripRoute.durationMinutes();

        BigDecimal fuelCost = BigDecimal.valueOf(totalDistance).multiply(fuelCostPerKm).setScale(2, RoundingMode.HALF_UP);
        BigDecimal laborCost = BigDecimal.valueOf(etaMinutes)
                .divide(new BigDecimal("60"), 2, RoundingMode.HALF_UP)
                .multiply(hourlyLaborCost)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal profit = expectedRevenue.subtract(fuelCost).subtract(laborCost).subtract(variableCost).setScale(2, RoundingMode.HALF_UP);

        return new RouteEstimate(pickupDistance, tripDistance, totalDistance, etaMinutes, tripRoute.provider(), fuelCost, laborCost, profit);
    }
}
