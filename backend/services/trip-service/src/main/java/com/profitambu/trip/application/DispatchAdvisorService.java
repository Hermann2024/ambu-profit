package com.profitambu.trip.application;

import com.profitambu.trip.domain.RouteEstimate;
import com.profitambu.trip.domain.RouteOptimizer;
import com.profitambu.trip.integration.AmbulanceClient;
import com.profitambu.trip.web.dto.DispatchEvaluationRequest;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
public class DispatchAdvisorService {

    private final AmbulanceClient ambulanceClient;
    private final RouteOptimizer routeOptimizer;

    public DispatchAdvisorService(AmbulanceClient ambulanceClient, RouteOptimizer routeOptimizer) {
        this.ambulanceClient = ambulanceClient;
        this.routeOptimizer = routeOptimizer;
    }

    public Map<String, Object> evaluate(DispatchEvaluationRequest request) {
        List<Map<String, Object>> ambulances = ambulanceClient.listAmbulances(request.tenantId());

        List<Map<String, Object>> candidates = ambulances.stream()
                .filter(ambulance -> "IDLE".equals(String.valueOf(ambulance.get("status"))))
                .map(ambulance -> toCandidate(ambulance, request))
                .sorted(Comparator.comparing(candidate -> ((Number) candidate.get("estimatedProfit")).doubleValue(), Comparator.reverseOrder()))
                .toList();

        return Map.of(
                "recommendedAmbulance", candidates.isEmpty() ? null : candidates.get(0),
                "candidates", candidates,
                "isProfitable", !candidates.isEmpty() && ((Number) candidates.get(0).get("estimatedProfit")).doubleValue() > 0
        );
    }

    private Map<String, Object> toCandidate(Map<String, Object> ambulance, DispatchEvaluationRequest request) {
        RouteEstimate estimate = routeOptimizer.estimate(
                ((Number) ambulance.get("latitude")).doubleValue(),
                ((Number) ambulance.get("longitude")).doubleValue(),
                request.pickupLatitude(),
                request.pickupLongitude(),
                request.dropoffLatitude(),
                request.dropoffLongitude(),
                request.expectedRevenue(),
                request.fuelCostPerKm(),
                request.hourlyLaborCost(),
                request.variableCost()
        );

        double score = Math.max(0, Math.min(100,
                60
                        + ((Number) ambulance.get("profitabilityScore")).doubleValue() * 0.2
                        - estimate.etaMinutes() * 0.6
                        + estimate.estimatedProfit().doubleValue() * 0.4
        ));

        Map<String, Object> candidate = new LinkedHashMap<>();
        candidate.put("ambulanceId", ambulance.get("id"));
        candidate.put("label", ambulance.get("label"));
        candidate.put("zone", ambulance.get("zone"));
        candidate.put("pickupDistanceKm", round(estimate.pickupDistanceKm()));
        candidate.put("tripDistanceKm", round(estimate.tripDistanceKm()));
        candidate.put("totalDistanceKm", round(estimate.totalDistanceKm()));
        candidate.put("etaMinutes", round(estimate.etaMinutes()));
        candidate.put("routeProvider", estimate.provider());
        candidate.put("routePath", List.of(
                List.of(((Number) ambulance.get("longitude")).doubleValue(), ((Number) ambulance.get("latitude")).doubleValue()),
                List.of(request.pickupLongitude(), request.pickupLatitude()),
                List.of(request.dropoffLongitude(), request.dropoffLatitude())
        ));
        candidate.put("estimatedFuelCost", estimate.estimatedFuelCost());
        candidate.put("estimatedLaborCost", estimate.estimatedLaborCost());
        candidate.put("estimatedProfit", estimate.estimatedProfit());
        candidate.put("dispatchScore", round(score));
        return candidate;
    }

    private double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
