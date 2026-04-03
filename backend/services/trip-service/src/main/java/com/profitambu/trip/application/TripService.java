package com.profitambu.trip.application;

import com.profitambu.common.events.TripProfitUpdatedEvent;
import com.profitambu.trip.domain.TripPricingInput;
import com.profitambu.trip.domain.TripProfitBreakdown;
import com.profitambu.trip.domain.TripProfitCalculator;
import com.profitambu.trip.domain.TripStatus;
import com.profitambu.trip.persistence.TripEntity;
import com.profitambu.trip.persistence.TripRepository;
import com.profitambu.trip.web.dto.TripRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class TripService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TripService.class);

    private final TripRepository tripRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final TripProfitCalculator calculator = new TripProfitCalculator();

    public TripService(TripRepository tripRepository, KafkaTemplate<String, Object> kafkaTemplate) {
        this.tripRepository = tripRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    public Map<String, Object> createTrip(TripRequest request) {
        String tripId = UUID.randomUUID().toString();
        TripProfitBreakdown breakdown = calculator.calculate(new TripPricingInput(
                request.revenue(),
                request.distanceKm(),
                request.durationMinutes(),
                request.fuelCostPerKm(),
                request.hourlyLaborCost(),
                request.variableCost()
        ));

        TripEntity entity = new TripEntity();
        entity.setId(tripId);
        entity.setTenantId(request.tenantId());
        entity.setAmbulanceId(request.ambulanceId());
        entity.setEmployeeId(request.employeeId());
        entity.setStatus(TripStatus.CREATED);
        entity.setRevenue(request.revenue());
        entity.setDistanceKm(request.distanceKm());
        entity.setDurationMinutes(request.durationMinutes());
        entity.setFuelCost(breakdown.fuelCost());
        entity.setLaborCost(breakdown.laborCost());
        entity.setVariableCost(breakdown.variableCost());
        entity.setProfit(breakdown.profit());
        entity.setCreatedAt(Instant.now());
        tripRepository.save(entity);

        try {
            kafkaTemplate.send("trip.profit.updated", tripId, new TripProfitUpdatedEvent(
                    request.tenantId(),
                    tripId,
                    request.ambulanceId(),
                    request.employeeId(),
                    breakdown.revenue(),
                    breakdown.fuelCost(),
                    breakdown.laborCost(),
                    breakdown.variableCost(),
                    breakdown.profit(),
                    Instant.now()
            ));
        } catch (Exception exception) {
            LOGGER.warn("Skipping trip.profit.updated publication for trip {} because Kafka is unavailable", tripId, exception);
        }

        return Map.of("tripId", tripId, "status", entity.getStatus(), "profit", breakdown.profit(), "breakdown", breakdown);
    }

    public List<Map<String, Object>> listRecentTrips(String tenantId) {
        return tripRepository.findTop20ByTenantIdOrderByCreatedAtDesc(tenantId).stream()
                .map(trip -> Map.<String, Object>of(
                        "tripId", trip.getId(),
                        "status", trip.getStatus(),
                        "ambulanceId", trip.getAmbulanceId(),
                        "employeeId", trip.getEmployeeId(),
                        "profit", trip.getProfit(),
                        "revenue", trip.getRevenue(),
                        "createdAt", trip.getCreatedAt()
                ))
                .toList();
    }
}
