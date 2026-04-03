package com.profitambu.analytics.web;

import com.profitambu.common.events.TripProfitUpdatedEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();
    private volatile TripProfitUpdatedEvent lastEvent = new TripProfitUpdatedEvent(
            "tenant-demo", "trip-101", "ambu-01", "emp-1",
            new BigDecimal("145.00"), new BigDecimal("18.30"), new BigDecimal("42.50"),
            new BigDecimal("12.00"), new BigDecimal("72.20"), Instant.now()
    );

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
    public Map<String, Object> overview() {
        return Map.of(
                "liveRevenue", 4280.0,
                "liveProfit", 1612.4,
                "activeTrips", 12,
                "idleAmbulances", 3,
                "bestZone", "Lyon Centre",
                "salesModeMessage", "Augmenter la couverture entre 17h et 19h sur Lyon 3 pour capter +12% de marge."
        );
    }

    @GetMapping("/timeseries")
    public Map<String, Object> timeseries(@RequestParam(name = "period", defaultValue = "day") String period) {
        return switch (period) {
            case "week" -> Map.of("period", "week", "labels", List.of("Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"), "profit", List.of(1220, 1340, 1190, 1420, 1560, 1110, 980), "revenue", List.of(3100, 3360, 2980, 3510, 3890, 2840, 2500));
            case "month" -> Map.of("period", "month", "labels", List.of("S1", "S2", "S3", "S4"), "profit", List.of(8200, 9100, 8750, 9630), "revenue", List.of(21400, 22850, 22110, 24020));
            case "year" -> Map.of("period", "year", "labels", List.of("Jan", "Fev", "Mar", "Avr", "Mai", "Juin", "Juil", "Aou", "Sep", "Oct", "Nov", "Dec"), "profit", List.of(23100, 22800, 24400, 25200, 26100, 27400, 26800, 27900, 28600, 29500, 30100, 31800), "revenue", List.of(62100, 61500, 64900, 66300, 67900, 70100, 69300, 71200, 72900, 74800, 75600, 78100));
            default -> Map.of("period", "day", "labels", List.of("08h", "10h", "12h", "14h", "16h", "18h", "20h"), "profit", List.of(120, 280, 410, 520, 680, 740, 610), "revenue", List.of(300, 710, 980, 1240, 1490, 1680, 1450));
        };
    }

    @GetMapping("/comparisons")
    public List<Map<String, Object>> comparisons() {
        return List.of(
                Map.of("metric", "Profit", "today", 1612.4, "vsWeekAvg", 12.0, "vsMonthAvg", 18.4, "vsYearAvg", 21.9),
                Map.of("metric", "CA", "today", 4280.0, "vsWeekAvg", 9.2, "vsMonthAvg", 11.3, "vsYearAvg", 15.8),
                Map.of("metric", "Taux de trajets non rentables", "today", 6.0, "vsWeekAvg", -2.1, "vsMonthAvg", -3.2, "vsYearAvg", -4.4)
        );
    }

    @GetMapping("/benchmarks")
    public List<Map<String, Object>> benchmarks() {
        return List.of(
                Map.of("agency", "Lyon Centre", "revenue", 78100, "profit", 31800, "marginRate", 40.7, "utilization", 87),
                Map.of("agency", "Villeurbanne", "revenue", 62900, "profit", 24100, "marginRate", 38.3, "utilization", 81),
                Map.of("agency", "Bron", "revenue", 48100, "profit", 16200, "marginRate", 33.7, "utilization", 74)
        );
    }

    @GetMapping("/daily-brief")
    public Map<String, Object> dailyBrief() {
        return Map.of(
                "headline", "Journee positive mais marge a proteger sur les trajets a vide.",
                "topAction", "Pre-positionner une ambulance supplementaire sur Lyon Est entre 17h et 19h.",
                "risk", "3 courses en dessous du seuil de marge de securite.",
                "salesOpportunity", "La Clinique Saint-Jean peut generer +3200 EUR mensuels avec un contrat de nuit."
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
}
