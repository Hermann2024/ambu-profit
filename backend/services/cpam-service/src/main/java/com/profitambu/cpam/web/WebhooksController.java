package com.profitambu.cpam.web;

import com.profitambu.cpam.security.RequiredPlan;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/cpam/webhooks")
public class WebhooksController {

    @PostMapping("/register")
    @RequiredPlan(plans = {"PREMIUM"}, feature = "Webhooks")
    public ResponseEntity<Map<String, Object>> registerWebhook(@RequestParam String tenantId, @RequestParam String url, @RequestParam String event) {
        // Mock webhook registration
        Map<String, Object> response = new HashMap<>();
        response.put("webhookId", "webhook_" + System.currentTimeMillis());
        response.put("tenantId", tenantId);
        response.put("url", url);
        response.put("event", event);
        response.put("status", "ACTIVE");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/test/{webhookId}")
    @RequiredPlan(plans = {"PREMIUM"}, feature = "Webhooks")
    public ResponseEntity<String> testWebhook(@PathVariable String webhookId) {
        // Test webhook delivery
        return ResponseEntity.ok("{\"message\": \"Webhook test sent to " + webhookId + "\"}");
    }

    @GetMapping("/events")
    @RequiredPlan(plans = {"PREMIUM"}, feature = "Webhooks")
    public ResponseEntity<String> listWebhookEvents() {
        return ResponseEntity.ok("""
            {
              "events": [
                "invoice.created",
                "invoice.sent",
                "invoice.approved",
                "invoice.rejected",
                "claim.submitted",
                "claim.approved",
                "notification.sent",
                "prediction.generated"
              ]
            }
            """);
    }

    @DeleteMapping("/{webhookId}")
    @RequiredPlan(plans = {"PREMIUM"}, feature = "Webhooks")
    public ResponseEntity<String> deleteWebhook(@PathVariable String webhookId) {
        return ResponseEntity.ok("{\"message\": \"Webhook " + webhookId + " deleted\"}");
    }
}