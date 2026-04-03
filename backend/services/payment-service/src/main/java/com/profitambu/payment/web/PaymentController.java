package com.profitambu.payment.web;

import com.profitambu.payment.domain.PlanCatalog;
import com.profitambu.payment.service.StripeBillingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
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

    @GetMapping("/checkout/session")
    public StripeBillingService.CheckoutSessionStatus checkoutSession(@RequestParam(name = "sessionId") String sessionId) {
        return stripeBillingService.getCheckoutSessionStatus(sessionId);
    }

    @PostMapping("/sepa/setup")
    public StripeBillingService.SepaSetupResult createSepaSetup(@Valid @RequestBody SepaSetupRequest request) {
        return stripeBillingService.createSepaSetupSession(request.customerId(), request.subscriptionId());
    }

    @PostMapping("/sepa/activate")
    public StripeBillingService.SepaActivationResult activateSepa(@Valid @RequestBody SepaActivationRequest request) {
        return stripeBillingService.activateSepaForRenewals(request.sessionId());
    }

    @PostMapping("/portal")
    public StripeBillingService.PortalResult portal(@Valid @RequestBody PortalRequest request) {
        return stripeBillingService.createPortalSession(request.customerId(), request.returnUrl());
    }

    @PostMapping("/webhook")
    @ResponseStatus(HttpStatus.OK)
    public StripeBillingService.WebhookResult webhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String signatureHeader
    ) {
        return stripeBillingService.handleStripeWebhook(payload, signatureHeader);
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

    public record SepaSetupRequest(
            @NotBlank String customerId,
            @NotBlank String subscriptionId
    ) {
    }

    public record SepaActivationRequest(
            @NotBlank String sessionId
    ) {
    }
}
