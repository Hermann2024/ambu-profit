package com.profitambu.user.web;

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
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final RestClient tripClient;
    private final RestClient ambulanceClient;

    public UserController(
            @Value("${clients.trip-service.base-url:http://localhost:8084}") String tripServiceBaseUrl,
            @Value("${clients.ambulance-service.base-url:http://localhost:8083}") String ambulanceServiceBaseUrl
    ) {
        this.tripClient = RestClient.builder().baseUrl(tripServiceBaseUrl).build();
        this.ambulanceClient = RestClient.builder().baseUrl(ambulanceServiceBaseUrl).build();
    }

    @GetMapping
    public List<Map<String, Object>> listUsers(@RequestParam(name = "tenantId", defaultValue = "tenant-demo") String tenantId) {
        List<TripSnapshot> trips = fetchTrips(tenantId);
        return trips.stream()
                .collect(LinkedHashMap<String, EmployeeAccumulator>::new,
                        (accumulator, trip) -> accumulator.computeIfAbsent(trip.employeeId(), ignored -> new EmployeeAccumulator(trip.employeeId())).register(trip),
                        Map::putAll)
                .values().stream()
                .sorted(Comparator.comparing(EmployeeAccumulator::profit).reversed())
                .map(employee -> Map.<String, Object>of(
                        "id", employee.id(),
                        "name", employee.displayName(),
                        "role", employee.role(),
                        "missions", employee.missions(),
                        "profit", round(employee.profit())
                ))
                .toList();
    }

    @GetMapping("/prescribers")
    public List<Map<String, Object>> prescribers(@RequestParam(name = "tenantId", defaultValue = "tenant-demo") String tenantId) {
        DashboardData data = loadData(tenantId);
        return data.byZone().values().stream()
                .sorted(Comparator.comparing(ZoneAccount::profit).reversed())
                .limit(3)
                .map(zone -> Map.<String, Object>of(
                        "id", zone.id(),
                        "name", zone.accountName(),
                        "monthlyRevenue", round(zone.revenue()),
                        "monthlyProfit", round(zone.profit()),
                        "missions", zone.missions(),
                        "trend", zone.trend()
                ))
                .toList();
    }

    @GetMapping("/sales-opportunities")
    public List<Map<String, Object>> salesOpportunities(@RequestParam(name = "tenantId", defaultValue = "tenant-demo") String tenantId) {
        DashboardData data = loadData(tenantId);
        return data.byZone().values().stream()
                .sorted(Comparator.comparing(ZoneAccount::opportunityScore).reversed())
                .limit(3)
                .map(zone -> Map.<String, Object>of(
                        "account", zone.accountName(),
                        "action", salesAction(zone),
                        "impact", impactText(zone)
                ))
                .toList();
    }

    private DashboardData loadData(String tenantId) {
        Map<String, String> zonesByAmbulance = fetchAmbulances(tenantId).stream()
                .collect(LinkedHashMap::new, (map, ambulance) -> map.put(ambulance.id(), ambulance.zone()), Map::putAll);
        Map<String, ZoneAccount> byZone = new LinkedHashMap<>();
        for (TripSnapshot trip : fetchTrips(tenantId)) {
            String zone = zonesByAmbulance.getOrDefault(trip.ambulanceId(), "Zone inconnue");
            byZone.computeIfAbsent(zone, this::createZoneAccount).register(trip);
        }
        return new DashboardData(byZone);
    }

    private List<TripSnapshot> fetchTrips(String tenantId) {
        try {
            List<Map<String, Object>> payload = tripClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/api/trips/live").queryParam("tenantId", tenantId).build())
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            if (payload == null) {
                return List.of();
            }
            return payload.stream().map(this::toTripSnapshot).toList();
        } catch (RestClientException exception) {
            return List.of();
        }
    }

    private List<AmbulanceSnapshot> fetchAmbulances(String tenantId) {
        try {
            List<Map<String, Object>> payload = ambulanceClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/api/ambulances").queryParam("tenantId", tenantId).build())
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            if (payload == null) {
                return List.of();
            }
            return payload.stream().map(this::toAmbulanceSnapshot).toList();
        } catch (RestClientException exception) {
            return List.of();
        }
    }

    private TripSnapshot toTripSnapshot(Map<String, Object> payload) {
        return new TripSnapshot(
                String.valueOf(payload.getOrDefault("tripId", "")),
                String.valueOf(payload.getOrDefault("ambulanceId", "")),
                String.valueOf(payload.getOrDefault("employeeId", "emp-unknown")),
                asDouble(payload.get("revenue")),
                asDouble(payload.get("profit")),
                asInstant(payload.get("createdAt"))
        );
    }

    private AmbulanceSnapshot toAmbulanceSnapshot(Map<String, Object> payload) {
        return new AmbulanceSnapshot(
                String.valueOf(payload.getOrDefault("id", "")),
                String.valueOf(payload.getOrDefault("zone", "Zone inconnue"))
        );
    }

    private ZoneAccount createZoneAccount(String zone) {
        String sanitized = zone.toLowerCase(Locale.ROOT).replace(" ", "-");
        return new ZoneAccount("acc-" + sanitized, "Clinique " + zone, zone);
    }

    private String salesAction(ZoneAccount zone) {
        return zone.profit() >= 0
                ? "Proposer un contrat prioritaire sur " + zone.zone()
                : "Requalifier les dossiers peu rentables sur " + zone.zone();
    }

    private String impactText(ZoneAccount zone) {
        double uplift = Math.max(1200.0d, zone.revenue() * 0.12d);
        return "+" + (int) round(uplift) + " EUR / mois";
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

    private record DashboardData(Map<String, ZoneAccount> byZone) {
    }

    private record TripSnapshot(
            String tripId,
            String ambulanceId,
            String employeeId,
            double revenue,
            double profit,
            Instant createdAt
    ) {
    }

    private record AmbulanceSnapshot(String id, String zone) {
    }

    private static final class EmployeeAccumulator {
        private final String id;
        private int missions;
        private double profit;

        private EmployeeAccumulator(String id) {
            this.id = id;
        }

        void register(TripSnapshot trip) {
            missions++;
            profit += trip.profit();
        }

        String id() {
            return id;
        }

        String displayName() {
            return "Equipe " + id.toUpperCase(Locale.ROOT);
        }

        String role() {
            return missions > 3 ? "Ambulancier senior" : "Ambulancier";
        }

        int missions() {
            return missions;
        }

        double profit() {
            return profit;
        }
    }

    private static final class ZoneAccount {
        private final String id;
        private final String accountName;
        private final String zone;
        private int missions;
        private double revenue;
        private double profit;
        private Instant latestTripAt = Instant.EPOCH;
        private Instant oldestTripAt = Instant.now();

        private ZoneAccount(String id, String accountName, String zone) {
            this.id = id;
            this.accountName = accountName;
            this.zone = zone;
        }

        void register(TripSnapshot trip) {
            missions++;
            revenue += trip.revenue();
            profit += trip.profit();
            if (trip.createdAt().isAfter(latestTripAt)) {
                latestTripAt = trip.createdAt();
            }
            if (trip.createdAt().isBefore(oldestTripAt)) {
                oldestTripAt = trip.createdAt();
            }
        }

        String id() {
            return id;
        }

        String accountName() {
            return accountName;
        }

        String zone() {
            return zone;
        }

        int missions() {
            return missions;
        }

        double revenue() {
            return revenue;
        }

        double profit() {
            return profit;
        }

        String trend() {
            double ageDays = Math.max(1.0d, latestTripAt.atOffset(ZoneOffset.UTC).toEpochSecond() - oldestTripAt.atOffset(ZoneOffset.UTC).toEpochSecond());
            double intensity = Math.min(24.0d, (missions * 86400.0d) / ageDays);
            return String.format(Locale.US, "+%.0f%%", Math.max(6.0d, intensity * 3.0d));
        }

        double opportunityScore() {
            return profit + (missions * 8.0d);
        }
    }
}
