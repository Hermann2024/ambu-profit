package com.profitambu.trip.web;

import com.profitambu.common.events.TripProfitUpdatedEvent;
import jakarta.validation.Valid;
import com.profitambu.trip.application.TripService;
import com.profitambu.trip.application.DispatchAdvisorService;
import com.profitambu.trip.application.ProfitSimulationService;
import com.profitambu.trip.web.dto.DispatchEvaluationRequest;
import com.profitambu.trip.web.dto.ProfitSimulationRequest;
import com.profitambu.trip.web.dto.TripRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/trips")
public class TripController {

    private final TripService tripService;
    private final DispatchAdvisorService dispatchAdvisorService;
    private final ProfitSimulationService profitSimulationService;

    public TripController(
            TripService tripService,
            DispatchAdvisorService dispatchAdvisorService,
            ProfitSimulationService profitSimulationService
    ) {
        this.tripService = tripService;
        this.dispatchAdvisorService = dispatchAdvisorService;
        this.profitSimulationService = profitSimulationService;
    }

    @PostMapping
    public Map<String, Object> createTrip(@Valid @RequestBody TripRequest request) {
        return tripService.createTrip(request);
    }

    @GetMapping("/live")
    public List<Map<String, Object>> liveTrips(@RequestParam(name = "tenantId", defaultValue = "tenant-demo") String tenantId) {
        List<Map<String, Object>> trips = tripService.listRecentTrips(tenantId);
        if (!trips.isEmpty()) {
            return trips;
        }
        return List.of(
            Map.of("tripId", "trip-101", "status", "IN_PROGRESS", "profit", 48.20, "zone", "Lyon 3"),
            Map.of("tripId", "trip-102", "status", "ASSIGNED", "profit", 19.50, "zone", "Villeurbanne")
        );
    }

    @PostMapping("/dispatch/evaluate")
    public Map<String, Object> evaluateDispatch(@Valid @RequestBody DispatchEvaluationRequest request) {
        return dispatchAdvisorService.evaluate(request);
    }

    @PostMapping("/simulate/profit")
    public Map<String, Object> simulateProfit(@Valid @RequestBody ProfitSimulationRequest request) {
        return profitSimulationService.simulate(request);
    }
}
