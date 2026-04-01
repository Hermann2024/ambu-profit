package com.profitambu.payment.web;

import com.profitambu.payment.domain.PlanCatalog;
import com.profitambu.payment.service.StripeBillingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final StripeBillingService stripeBillingService;

    public PaymentController(StripeBillingService stripeBillingService) {
        this.stripeBillingService = stripeBillingService;
    }

    @GetMapping("/plans")
    public List<Map<String, Object>> plans() {
        return PlanCatalog.all().stream()
                .map(plan -> Map.<String, Object>of(
                        "code", plan.code(),
                        "price", plan.unitAmountCents() / 100,
                        "trialDays", plan.trialDays(),
                        "recommended", plan.recommended()
                ))
                .toList();
    }

    @PostMapping("/checkout")
    public StripeBillingService.CheckoutResult checkout(@Valid @RequestBody CheckoutRequest request) {
        return stripeBillingService.createCheckoutSession(request.planCode(), request.customerEmail(), request.tenantId());
    }

    @PostMapping("/portal")
    public StripeBillingService.PortalResult portal(@Valid @RequestBody PortalRequest request) {
        return stripeBillingService.createPortalSession(request.customerId(), request.returnUrl());
    }

    public record CheckoutRequest(
            @NotBlank String planCode,
            @Email String customerEmail,
            String tenantId
    ) {
    }

    public record PortalRequest(
            @NotBlank String customerId,
            String returnUrl
    ) {
    }
}
