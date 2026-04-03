package com.profitambu.notification.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final RestClient tripClient;
    private final RestClient ambulanceClient;

    public NotificationController(
            @Value("${clients.trip-service.base-url:http://localhost:8084}") String tripServiceBaseUrl,
            @Value("${clients.ambulance-service.base-url:http://localhost:8083}") String ambulanceServiceBaseUrl
    ) {
        this.tripClient = RestClient.builder().baseUrl(tripServiceBaseUrl).build();
        this.ambulanceClient = RestClient.builder().baseUrl(ambulanceServiceBaseUrl).build();
    }

    @GetMapping
    public List<Map<String, Object>> feed(@RequestParam(name = "tenantId", defaultValue = "tenant-demo") String tenantId) {
        DashboardSignals signals = loadSignals(tenantId);
        Map<String, Object> lowMargin = Map.of(
                "severity", signals.lowMarginTrips() > 0 ? "HIGH" : "LOW",
                "title", signals.lowMarginTrips() > 0 ? "Course peu rentable" : "Marge sous controle",
                "message", signals.lowMarginTrips() > 0
                        ? signals.lowMarginTrips() + " course(s) recente(s) sont sous le seuil de marge."
                        : "Aucune course recente sous le seuil de vigilance."
        );
        Map<String, Object> fleet = Map.of(
                "severity", signals.idleAmbulances() >= 2 ? "MEDIUM" : "LOW",
                "title", "Etat flotte",
                "message", signals.idleAmbulances() >= 2
                        ? signals.idleAmbulances() + " ambulances sont disponibles pour renforcer la zone la plus rentable."
                        : "La flotte reste globalement absorbee par les missions en cours."
        );
        Map<String, Object> opportunity = Map.of(
                "severity", "LOW",
                "title", "Priorite commerciale",
                "message", "Capitaliser sur " + signals.bestZone() + " pour convertir la demande la plus rentable en contrat recurrent."
        );
        return List.of(lowMargin, fleet, opportunity);
    }

    @GetMapping("/profit-alerts")
    public List<Map<String, Object>> profitAlerts(@RequestParam(name = "tenantId", defaultValue = "tenant-demo") String tenantId) {
        DashboardSignals signals = loadSignals(tenantId);
        return signals.trips().stream()
                .filter(trip -> trip.profit() <= 20.0d)
                .sorted(Comparator.comparing(TripSignal::profit))
                .limit(5)
                .map(trip -> Map.<String, Object>of(
                        "tripId", trip.tripId(),
                        "severity", severityFor(trip.profit()),
                        "profit", round(trip.profit()),
                        "reason", reasonFor(trip)
                ))
                .toList();
    }

    private DashboardSignals loadSignals(String tenantId) {
        List<TripSignal> trips = fetchTrips(tenantId);
        List<Map<String, Object>> ambulances = fetchAmbulances(tenantId);
        Map<String, String> zonesByAmbulance = new LinkedHashMap<>();
        int idleAmbulances = 0;
        for (Map<String, Object> ambulance : ambulances) {
            String ambulanceId = String.valueOf(ambulance.getOrDefault("id", ""));
            String zone = String.valueOf(ambulance.getOrDefault("zone", "Zone inconnue"));
            zonesByAmbulance.put(ambulanceId, zone);
            if ("IDLE".equals(String.valueOf(ambulance.getOrDefault("status", "")))) {
                idleAmbulances++;
            }
        }
        String bestZone = trips.stream()
                .collect(LinkedHashMap<String, Double>::new,
                        (accumulator, trip) -> accumulator.merge(zonesByAmbulance.getOrDefault(trip.ambulanceId(), "Zone inconnue"), trip.profit(), Double::sum),
                        Map::putAll)
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("la zone la plus active");
        long lowMarginTrips = trips.stream()
                .filter(trip -> !trip.createdAt().isBefore(Instant.now().minus(1, ChronoUnit.DAYS)))
                .filter(trip -> trip.profit() <= 15.0d)
                .count();
        return new DashboardSignals(trips, idleAmbulances, lowMarginTrips, bestZone, zonesByAmbulance);
    }

    private List<TripSignal> fetchTrips(String tenantId) {
        try {
            List<Map<String, Object>> payload = tripClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/api/trips/live").queryParam("tenantId", tenantId).build())
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            if (payload == null) {
                return List.of();
            }
            return payload.stream()
                    .map(item -> new TripSignal(
                            String.valueOf(item.getOrDefault("tripId", "")),
                            String.valueOf(item.getOrDefault("ambulanceId", "")),
                            asDouble(item.get("profit")),
                            asInstant(item.get("createdAt"))
                    ))
                    .toList();
        } catch (RestClientException exception) {
            return List.of();
        }
    }

    private List<Map<String, Object>> fetchAmbulances(String tenantId) {
        try {
            List<Map<String, Object>> payload = ambulanceClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/api/ambulances").queryParam("tenantId", tenantId).build())
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            return payload == null ? List.of() : payload;
        } catch (RestClientException exception) {
            return List.of();
        }
    }

    private String severityFor(double profit) {
        if (profit <= 0.0d) {
            return "HIGH";
        }
        if (profit <= 10.0d) {
            return "MEDIUM";
        }
        return "LOW";
    }

    private String reasonFor(TripSignal trip) {
        if (trip.profit() <= 0.0d) {
            return "Marge negative detectee sur la course recente.";
        }
        if (trip.profit() <= 10.0d) {
            return "Marge sous seuil de securite, arbitrage recommande.";
        }
        return "Course a surveiller avant repetition sur la meme zone.";
    }

    private double asDouble(Object value) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        if (value == null) {
            return 0.0d;
        }
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (NumberFormatException exception) {
            return 0.0d;
        }
    }

    private Instant asInstant(Object value) {
        if (value == null) {
            return Instant.EPOCH;
        }
        try {
            return Instant.parse(String.valueOf(value));
        } catch (Exception exception) {
            return Instant.EPOCH;
        }
    }

    private double round(double value) {
        return Math.round(value * 10.0d) / 10.0d;
    }

    private record DashboardSignals(
            List<TripSignal> trips,
            int idleAmbulances,
            long lowMarginTrips,
            String bestZone,
            Map<String, String> zonesByAmbulance
    ) {
    }

    private record TripSignal(String tripId, String ambulanceId, double profit, Instant createdAt) {
    }
}
