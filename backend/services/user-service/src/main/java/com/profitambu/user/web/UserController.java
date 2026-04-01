package com.profitambu.user.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @GetMapping
    public List<Map<String, Object>> listUsers() {
        return List.of(
                Map.of("id", "emp-1", "name", "Sofia Martin", "role", "Ambulancier"),
                Map.of("id", "emp-2", "name", "Nassim Benali", "role", "Dispatcher")
        );
    }

    @GetMapping("/prescribers")
    public List<Map<String, Object>> prescribers() {
        return List.of(
                Map.of("id", "cli-01", "name", "Clinique Saint-Jean", "monthlyRevenue", 18400, "monthlyProfit", 6920, "missions", 148, "trend", "+14%"),
                Map.of("id", "hop-02", "name", "Hopital Lyon Est", "monthlyRevenue", 12600, "monthlyProfit", 4010, "missions", 103, "trend", "+8%"),
                Map.of("id", "ehp-03", "name", "Residence des Tilleuls", "monthlyRevenue", 7900, "monthlyProfit", 3180, "missions", 74, "trend", "+19%")
        );
    }

    @GetMapping("/sales-opportunities")
    public List<Map<String, Object>> salesOpportunities() {
        return List.of(
                Map.of("account", "Clinique Saint-Jean", "action", "Proposer un contrat prioritaire de nuit", "impact", "+3200 EUR / mois"),
                Map.of("account", "Maison Medicale Part-Dieu", "action", "Relancer le devis en attente", "impact", "+22 missions / mois"),
                Map.of("account", "Hopital Lyon Est", "action", "Negocier une meilleure repartition des transports programmees", "impact", "+11% de marge")
        );
    }
}
