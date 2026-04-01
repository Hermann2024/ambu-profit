package com.profitambu.notification.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @GetMapping
    public List<Map<String, Object>> feed() {
        return List.of(
                Map.of("severity", "HIGH", "title", "Course peu rentable", "message", "La course trip-102 est sous le seuil de marge."),
                Map.of("severity", "MEDIUM", "title", "Pic d'activite", "message", "Renforcer la zone Lyon Est entre 17h30 et 19h00.")
        );
    }

    @GetMapping("/profit-alerts")
    public List<Map<String, Object>> profitAlerts() {
        return List.of(
                Map.of("tripId", "trip-188", "severity", "HIGH", "profit", -6.8, "reason", "Temps d'attente eleve + trajet a vide"),
                Map.of("tripId", "trip-194", "severity", "MEDIUM", "profit", 8.3, "reason", "Marge sous seuil de securite"),
                Map.of("tripId", "trip-201", "severity", "HIGH", "profit", -12.5, "reason", "Distance de prise en charge trop longue")
        );
    }
}
