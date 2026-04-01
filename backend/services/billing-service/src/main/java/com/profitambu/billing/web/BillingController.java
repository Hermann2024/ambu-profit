package com.profitambu.billing.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/billing")
public class BillingController {

    @GetMapping("/invoices")
    public List<Map<String, Object>> invoices() {
        return List.of(
                Map.of("invoiceId", "inv-2026-001", "payer", "CPAM", "amount", 2210.0, "status", "READY"),
                Map.of("invoiceId", "inv-2026-002", "payer", "Mutuelle Lyonnaise", "amount", 810.0, "status", "SENT")
        );
    }
}
