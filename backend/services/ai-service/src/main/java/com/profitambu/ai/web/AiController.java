package com.profitambu.ai.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    @GetMapping("/recommendations")
    public List<Map<String, Object>> recommendations() {
        return List.of(
                Map.of("type", "DEMAND", "title", "Pre-positionner 2 ambulances a Villeurbanne", "impact", "+9% de marge potentielle ce soir"),
                Map.of("type", "SALES", "title", "Cibler la clinique Saint-Jean", "impact", "48 courses supplementaires estimees par mois"),
                Map.of("type", "OPERATIONS", "title", "Reequilibrer l'equipe de nuit", "impact", "-13% de temps mort")
        );
    }
}
