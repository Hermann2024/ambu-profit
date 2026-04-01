package com.profitambu.cpam.web;

import com.profitambu.cpam.application.PlanFeatureService;
import com.profitambu.cpam.domain.PlanFeature;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/cpam/plan-features")
public class PlanFeatureController {

    private final PlanFeatureService planFeatureService;

    public PlanFeatureController(PlanFeatureService planFeatureService) {
        this.planFeatureService = planFeatureService;
    }

    @PostMapping("/init")
    public ResponseEntity<String> initializePlanFeatures() {
        planFeatureService.initializePlanFeatures();
        return ResponseEntity.ok("Plan features initialized");
    }

    @GetMapping("/{planCode}")
    public ResponseEntity<PlanFeature> getPlanFeatures(@PathVariable String planCode) {
        Optional<PlanFeature> planFeature = planFeatureService.getPlanFeatures(planCode);
        return planFeature.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{planCode}/has-feature")
    public ResponseEntity<Boolean> hasFeature(@PathVariable String planCode, @RequestParam String featureName) {
        boolean hasFeature = planFeatureService.hasFeature(planCode, featureName);
        return ResponseEntity.ok(hasFeature);
    }
}