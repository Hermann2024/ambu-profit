package com.profitambu.analytics.web;

import com.profitambu.common.events.TripProfitUpdatedEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();
    private final RestClient tripClient;
    private final RestClient ambulanceClient;
    private volatile TripProfitUpdatedEvent lastEvent = new TripProfitUpdatedEvent(
            "tenant-demo", "trip-101", "ambu-01", "emp-1",
            new BigDecimal("145.00"), new BigDecimal("18.30"), new BigDecimal("42.50"),
            new BigDecimal("12.00"), new BigDecimal("72.20"), Instant.now()
    );

    public AnalyticsController(
            @Value("${clients.trip-service.base-url:http://localhost:8084}") String tripServiceBaseUrl,
            @Value("${clients.ambulance-service.base-url:http://localhost:8083}") String ambulanceServiceBaseUrl
    ) {
        this.tripClient = RestClient.builder().baseUrl(tripServiceBaseUrl).build();
        this.ambulanceClient = RestClient.builder().baseUrl(ambulanceServiceBaseUrl).build();
    }

    @GetMapping("/stream")
    public SseEmitter stream() {
        SseEmitter emitter = new SseEmitter(0L);
        emitters.add(emitter);
        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        try {
            emitter.send(SseEmitter.event().name("profit-update").data(lastEvent));
        } catch (IOException ignored) {
        }
        return emitter;
    }

    @GetMapping("/overview")
    public Map<String, Object> overview(@RequestParam(name = "tenantId", defaultValue = "tenant-demo") String tenantId) {
        DashboardData data = loadData(tenantId);
        double liveRevenue = sumTrips(data.trips(), TripMetrics::revenue);
        double liveProfit = sumTrips(data.trips(), TripMetrics::profit);
        String bestZone = zoneSummaries(data).stream()
                .max(Comparator.comparing(ZoneSummary::profit))
                .map(ZoneSummary::zone)
                .orElse("Aucune zone active");

        return Map.of(
                "liveRevenue", round(liveRevenue),
                "liveProfit", round(liveProfit),
                "activeTrips", data.trips().size(),
                "idleAmbulances", (int) data.ambulances().stream().filter(ambulance -> "IDLE".equals(ambulance.status())).count(),
                "bestZone", bestZone,
                "salesModeMessage", buildSalesModeMessage(data)
        );
    }

    @GetMapping("/timeseries")
    public Map<String, Object> timeseries(
            @RequestParam(name = "period", defaultValue = "day") String period,
            @RequestParam(name = "tenantId", defaultValue = "tenant-demo") String tenantId
    ) {
        DashboardData data = loadData(tenantId);
        return switch (period) {
            case "week" -> buildWeekSeries(data.trips());
            case "month" -> buildMonthSeries(data.trips());
            case "year" -> buildYearSeries(data.trips());
            default -> buildDaySeries(data.trips());
        };
    }

    @GetMapping("/comparisons")
    public List<Map<String, Object>> comparisons(@RequestParam(name = "tenantId", defaultValue = "tenant-demo") String tenantId) {
        DashboardData data = loadData(tenantId);
        double todayProfit = sumSince(data.trips(), Instant.now().minus(1, ChronoUnit.DAYS), TripMetrics::profit);
        double todayRevenue = sumSince(data.trips(), Instant.now().minus(1, ChronoUnit.DAYS), TripMetrics::revenue);
        double todayUnprofitableRate = percentage(unprofitableTripsSince(data.trips(), Instant.now().minus(1, ChronoUnit.DAYS)), tripsSince(data.trips(), Instant.now().minus(1, ChronoUnit.DAYS)));

        return List.of(
                comparison("Profit", todayProfit,
                        averagePerDay(data.trips(), 7, TripMetrics::profit),
                        averagePerDay(data.trips(), 30, TripMetrics::profit),
                        averagePerDay(data.trips(), 365, TripMetrics::profit)),
                comparison("CA", todayRevenue,
                        averagePerDay(data.trips(), 7, TripMetrics::revenue),
                        averagePerDay(data.trips(), 30, TripMetrics::revenue),
                        averagePerDay(data.trips(), 365, TripMetrics::revenue)),
                comparison("Trajets non rentables", todayUnprofitableRate,
                        averageUnprofitableRate(data.trips(), 7),
                        averageUnprofitableRate(data.trips(), 30),
                        averageUnprofitableRate(data.trips(), 365))
        );
    }

    @GetMapping("/benchmarks")
    public List<Map<String, Object>> benchmarks(@RequestParam(name = "tenantId", defaultValue = "tenant-demo") String tenantId) {
        return zoneSummaries(loadData(tenantId)).stream()
                .sorted(Comparator.comparing(ZoneSummary::profit).reversed())
                .limit(5)
                .map(summary -> Map.<String, Object>of(
                        "agency", summary.zone(),
                        "revenue", round(summary.revenue()),
                        "profit", round(summary.profit()),
                        "marginRate", round(percentage(summary.profit(), summary.revenue())),
                        "utilization", round(summary.utilization())
                ))
                .toList();
    }

    @GetMapping("/daily-brief")
    public Map<String, Object> dailyBrief(@RequestParam(name = "tenantId", defaultValue = "tenant-demo") String tenantId) {
        DashboardData data = loadData(tenantId);
        List<ZoneSummary> zones = zoneSummaries(data);
        ZoneSummary bestZone = zones.stream().max(Comparator.comparing(ZoneSummary::profit)).orElse(null);
        ZoneSummary weakestZone = zones.stream().min(Comparator.comparing(ZoneSummary::profit)).orElse(null);
        long lowMarginTrips = data.trips().stream().filter(trip -> trip.profit() <= 15.0d).count();

        return Map.of(
                "headline", headlineFor(data, lowMarginTrips),
                "topAction", bestZone == null
                        ? "Lancer davantage de missions pour constituer une base de pilotage."
                        : "Renforcer la couverture sur " + bestZone.zone() + " pour capter la demande la plus rentable.",
                "risk", lowMarginTrips == 0
                        ? "Aucun trajet sous le seuil de marge surveille sur la fenetre recente."
                        : lowMarginTrips + " trajets recents sont sous le seuil de marge de securite.",
                "salesOpportunity", salesOpportunityFor(bestZone, weakestZone)
        );
    }

    @KafkaListener(topics = "trip.profit.updated", groupId = "analytics-service")
    public void onTripProfitUpdated(TripProfitUpdatedEvent event) {
        lastEvent = event;
        emitters.forEach(emitter -> {
            try {
                emitter.send(SseEmitter.event().name("profit-update").data(event));
            } catch (IOException ex) {
                emitter.complete();
            }
        });
    }

    private DashboardData loadData(String tenantId) {
        List<TripMetrics> trips = fetchTrips(tenantId);
        List<AmbulanceSnapshot> ambulances = fetchAmbulances(tenantId);
        Map<String, AmbulanceSnapshot> ambulancesById = ambulances.stream()
                .collect(LinkedHashMap::new, (map, ambulance) -> map.put(ambulance.id(), ambulance), Map::putAll);
        return new DashboardData(trips, ambulances, ambulancesById);
    }

    private List<TripMetrics> fetchTrips(String tenantId) {
        try {
            List<Map<String, Object>> payload = tripClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/api/trips/live").queryParam("tenantId", tenantId).build())
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            if (payload == null) {
                return List.of();
            }
            return payload.stream().map(this::toTripMetrics).toList();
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

    private TripMetrics toTripMetrics(Map<String, Object> payload) {
        return new TripMetrics(
                String.valueOf(payload.getOrDefault("tripId", "")),
                String.valueOf(payload.getOrDefault("ambulanceId", "")),
                String.valueOf(payload.getOrDefault("employeeId", "")),
                asDouble(payload.get("revenue")),
                asDouble(payload.get("profit")),
                asInstant(payload.get("createdAt"))
        );
    }

    private AmbulanceSnapshot toAmbulanceSnapshot(Map<String, Object> payload) {
        return new AmbulanceSnapshot(
                String.valueOf(payload.getOrDefault("id", "")),
                String.valueOf(payload.getOrDefault("label", "")),
                String.valueOf(payload.getOrDefault("zone", "Zone inconnue")),
                String.valueOf(payload.getOrDefault("status", "UNKNOWN")),
                asDouble(payload.get("profitabilityScore"))
        );
    }

    private Map<String, Object> buildDaySeries(List<TripMetrics> trips) {
        Instant now = Instant.now();
        LinkedHashMap<String, double[]> buckets = new LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) {
            Instant bucketStart = now.minus((long) i * 3, ChronoUnit.HOURS);
            buckets.put(String.format("%02dh", bucketStart.atOffset(ZoneOffset.UTC).getHour()), new double[2]);
        }
        trips.forEach(trip -> buckets.entrySet().stream()
                .filter(entry -> trip.createdAt().isAfter(now.minus((long) (buckets.size() - 1 - new ArrayList<>(buckets.keySet()).indexOf(entry.getKey())) * 3, ChronoUnit.HOURS)))
                .reduce((first, second) -> second)
                .ifPresent(entry -> addTrip(entry.getValue(), trip)));
        return toSeriesPayload("day", buckets);
    }

    private Map<String, Object> buildWeekSeries(List<TripMetrics> trips) {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LinkedHashMap<String, double[]> buckets = new LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = today.minusDays(i);
            buckets.put(day.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.FRANCE), new double[2]);
        }
        trips.forEach(trip -> {
            LocalDate day = trip.createdAt().atOffset(ZoneOffset.UTC).toLocalDate();
            String label = day.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.FRANCE);
            if (buckets.containsKey(label)) {
                addTrip(buckets.get(label), trip);
            }
        });
        return toSeriesPayload("week", buckets);
    }

    private Map<String, Object> buildMonthSeries(List<TripMetrics> trips) {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LinkedHashMap<String, double[]> buckets = new LinkedHashMap<>();
        for (int i = 3; i >= 0; i--) {
            String bucketLabel = "S" + (4 - i);
            LocalDate start = today.minusWeeks(i).with(java.time.DayOfWeek.MONDAY);
            buckets.put(bucketLabel, new double[2]);
            LocalDate end = start.plusDays(6);
            trips.stream()
                    .filter(trip -> {
                        LocalDate tripDay = trip.createdAt().atOffset(ZoneOffset.UTC).toLocalDate();
                        return !tripDay.isBefore(start) && !tripDay.isAfter(end);
                    })
                    .forEach(trip -> addTrip(buckets.get(bucketLabel), trip));
        }
        return toSeriesPayload("month", buckets);
    }

    private Map<String, Object> buildYearSeries(List<TripMetrics> trips) {
        YearMonth currentMonth = YearMonth.now(ZoneOffset.UTC);
        LinkedHashMap<String, double[]> buckets = new LinkedHashMap<>();
        for (int i = 11; i >= 0; i--) {
            YearMonth month = currentMonth.minusMonths(i);
            String label = month.getMonth().getDisplayName(TextStyle.SHORT, Locale.FRANCE);
            buckets.put(capitalize(label), new double[2]);
            trips.stream()
                    .filter(trip -> YearMonth.from(trip.createdAt().atOffset(ZoneOffset.UTC)).equals(month))
                    .forEach(trip -> addTrip(buckets.get(capitalize(label)), trip));
        }
        return toSeriesPayload("year", buckets);
    }

    private List<ZoneSummary> zoneSummaries(DashboardData data) {
        Map<String, ZoneAccumulator> byZone = new LinkedHashMap<>();
        data.ambulances().forEach(ambulance -> byZone.computeIfAbsent(ambulance.zone(), ignored -> new ZoneAccumulator()).registerAmbulance(ambulance));
        data.trips().forEach(trip -> {
            AmbulanceSnapshot ambulance = data.ambulancesById().get(trip.ambulanceId());
            String zone = ambulance == null ? "Zone inconnue" : ambulance.zone();
            byZone.computeIfAbsent(zone, ignored -> new ZoneAccumulator()).registerTrip(trip);
        });
        return byZone.entrySet().stream()
                .map(entry -> entry.getValue().toSummary(entry.getKey()))
                .filter(summary -> summary.revenue() > 0 || summary.ambulanceCount() > 0)
                .toList();
    }

    private Map<String, Object> comparison(String metric, double today, double weekAvg, double monthAvg, double yearAvg) {
        return Map.of(
                "metric", metric,
                "today", round(today),
                "vsWeekAvg", formatDelta(today, weekAvg),
                "vsMonthAvg", formatDelta(today, monthAvg),
                "vsYearAvg", formatDelta(today, yearAvg)
        );
    }

    private String buildSalesModeMessage(DashboardData data) {
        List<ZoneSummary> zones = zoneSummaries(data);
        ZoneSummary targetZone = zones.stream()
                .sorted(Comparator.comparing(ZoneSummary::profit).reversed())
                .findFirst()
                .orElse(null);
        if (targetZone == null) {
            return "Accumuler davantage de trajets pour identifier la zone a plus forte marge.";
        }
        long idleCount = data.ambulances().stream().filter(ambulance -> "IDLE".equals(ambulance.status())).count();
        return "Allouer " + Math.max(1, idleCount) + " ambulance(s) supplementaire(s) sur " + targetZone.zone()
                + " pour proteger une marge moyenne de " + round(percentage(targetZone.profit(), targetZone.revenue())) + "%.";
    }

    private String headlineFor(DashboardData data, long lowMarginTrips) {
        double profit = sumTrips(data.trips(), TripMetrics::profit);
        if (data.trips().isEmpty()) {
            return "Aucune course recente, le tableau de pilotage attend les prochains trajets.";
        }
        if (lowMarginTrips > 0) {
            return "La journee reste positive, mais certaines courses compressent encore la marge.";
        }
        return profit > 0
                ? "Le portefeuille recent reste rentable avec une flotte globalement bien alignee."
                : "La marge recente est sous tension et demande une reallocation immediate.";
    }

    private String salesOpportunityFor(ZoneSummary bestZone, ZoneSummary weakestZone) {
        if (bestZone == null) {
            return "Construire un premier historique de trajets avant de pousser une opportunite commerciale ciblee.";
        }
        if (weakestZone == null || weakestZone.zone().equals(bestZone.zone())) {
            return "Proposer un accord prioritaire sur " + bestZone.zone() + " pour convertir la zone la plus rentable en contrat recurrent.";
        }
        return "Concentrer les rendez-vous commerciaux sur " + bestZone.zone()
                + " et requalifier les partenaires moins rentables de " + weakestZone.zone() + ".";
    }

    private Map<String, Object> toSeriesPayload(String period, LinkedHashMap<String, double[]> buckets) {
        List<String> labels = new ArrayList<>(buckets.keySet());
        List<Double> profit = buckets.values().stream().map(values -> round(values[0])).toList();
        List<Double> revenue = buckets.values().stream().map(values -> round(values[1])).toList();
        return Map.of("period", period, "labels", labels, "profit", profit, "revenue", revenue);
    }

    private void addTrip(double[] bucket, TripMetrics trip) {
        bucket[0] += trip.profit();
        bucket[1] += trip.revenue();
    }

    private double sumTrips(List<TripMetrics> trips, Function<TripMetrics, Double> extractor) {
        return round(trips.stream().mapToDouble(trip -> extractor.apply(trip)).sum());
    }

    private double sumSince(List<TripMetrics> trips, Instant since, Function<TripMetrics, Double> extractor) {
        return round(trips.stream().filter(trip -> !trip.createdAt().isBefore(since)).mapToDouble(trip -> extractor.apply(trip)).sum());
    }

    private int tripsSince(List<TripMetrics> trips, Instant since) {
        return (int) trips.stream().filter(trip -> !trip.createdAt().isBefore(since)).count();
    }

    private int unprofitableTripsSince(List<TripMetrics> trips, Instant since) {
        return (int) trips.stream().filter(trip -> !trip.createdAt().isBefore(since) && trip.profit() <= 0).count();
    }

    private double averagePerDay(List<TripMetrics> trips, int days, Function<TripMetrics, Double> extractor) {
        Instant since = Instant.now().minus(days, ChronoUnit.DAYS);
        double total = trips.stream()
                .filter(trip -> !trip.createdAt().isBefore(since))
                .mapToDouble(trip -> extractor.apply(trip))
                .sum();
        return days == 0 ? 0.0d : round(total / days);
    }

    private double averageUnprofitableRate(List<TripMetrics> trips, int days) {
        Instant since = Instant.now().minus(days, ChronoUnit.DAYS);
        int tripCount = tripsSince(trips, since);
        if (tripCount == 0) {
            return 0.0d;
        }
        return round(percentage(unprofitableTripsSince(trips, since), tripCount));
    }

    private String formatDelta(double current, double baseline) {
        double delta = baseline == 0.0d ? (current == 0.0d ? 0.0d : 100.0d) : ((current - baseline) / Math.abs(baseline)) * 100.0d;
        return String.format(Locale.US, "%+.1f%%", round(delta));
    }

    private double percentage(double value, double total) {
        if (total == 0.0d) {
            return 0.0d;
        }
        return (value / total) * 100.0d;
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
        if (value instanceof Instant instant) {
            return instant;
        }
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
        return BigDecimal.valueOf(value).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }

    private String capitalize(String label) {
        if (label == null || label.isBlank()) {
            return "";
        }
        String normalized = label.replace(".", "");
        return normalized.substring(0, 1).toUpperCase(Locale.ROOT) + normalized.substring(1);
    }

    private record DashboardData(
            List<TripMetrics> trips,
            List<AmbulanceSnapshot> ambulances,
            Map<String, AmbulanceSnapshot> ambulancesById
    ) {
    }

    private record TripMetrics(
            String tripId,
            String ambulanceId,
            String employeeId,
            double revenue,
            double profit,
            Instant createdAt
    ) {
    }

    private record AmbulanceSnapshot(
            String id,
            String label,
            String zone,
            String status,
            double profitabilityScore
    ) {
    }

    private record ZoneSummary(
            String zone,
            double revenue,
            double profit,
            double utilization,
            int ambulanceCount
    ) {
    }

    private static final class ZoneAccumulator {
        private double revenue;
        private double profit;
        private int ambulanceCount;
        private int idleCount;
        private int activeTrips;

        void registerAmbulance(AmbulanceSnapshot ambulance) {
            ambulanceCount++;
            if ("IDLE".equals(ambulance.status())) {
                idleCount++;
            }
        }

        void registerTrip(TripMetrics trip) {
            revenue += trip.revenue();
            profit += trip.profit();
            activeTrips++;
        }

        ZoneSummary toSummary(String zone) {
            double utilization = ambulanceCount == 0 ? 0.0d : ((double) (ambulanceCount - idleCount) / ambulanceCount) * 100.0d;
            if (activeTrips > 0 && ambulanceCount > 0) {
                utilization = Math.max(utilization, Math.min(100.0d, ((double) activeTrips / ambulanceCount) * 100.0d));
            }
            return new ZoneSummary(zone, revenue, profit, utilization, ambulanceCount);
        }
    }
}
