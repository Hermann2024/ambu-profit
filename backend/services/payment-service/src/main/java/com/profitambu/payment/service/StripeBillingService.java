package com.profitambu.payment.service;

import com.profitambu.payment.config.PaymentProperties;
import com.profitambu.payment.domain.PlanCatalog;
import com.profitambu.payment.domain.PlanCatalog.PlanDefinition;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

@Service
public class StripeBillingService {

    private final PaymentProperties properties;

    public StripeBillingService(PaymentProperties properties) {
        this.properties = properties;
    }

    public CheckoutResult createCheckoutSession(String planCode, String customerEmail, String tenantId) {
        PlanDefinition plan = PlanCatalog.byCode(planCode);
        if (plan == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown plan code.");
        }
        ensureStripeConfigured();

        Stripe.apiKey = resolveStripeSecretKey();

        SessionCreateParams.Builder builder = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.SUBSCRIPTION)
                .setSuccessUrl(properties.getCheckout().getSuccessUrl())
                .setCancelUrl(properties.getCheckout().getCancelUrl())
                .addLineItem(
                        SessionCreateParams.LineItem.builder()
                                .setQuantity(1L)
                                .setPriceData(
                                        SessionCreateParams.LineItem.PriceData.builder()
                                                .setCurrency(properties.getCheckout().getCurrency().toLowerCase(Locale.ROOT))
                                                .setUnitAmount(plan.unitAmountCents())
                                                .setRecurring(
                                                        SessionCreateParams.LineItem.PriceData.Recurring.builder()
                                                                .setInterval(SessionCreateParams.LineItem.PriceData.Recurring.Interval.MONTH)
                                                                .build()
                                                )
                                                .setProductData(
                                                        SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                .setName(plan.displayName())
                                                                .setDescription("Abonnement mensuel ProfitAmbu")
                                                                .putMetadata("planCode", plan.code())
                                                                .build()
                                                )
                                                .build()
                                )
                                .build()
                )
                .setSubscriptionData(
                        SessionCreateParams.SubscriptionData.builder()
                                .setTrialPeriodDays((long) plan.trialDays())
                                .putMetadata("planCode", plan.code())
                                .putMetadata("tenantId", tenantId == null ? "tenant-demo" : tenantId)
                                .build()
                )
                .putMetadata("planCode", plan.code())
                .putMetadata("tenantId", tenantId == null ? "tenant-demo" : tenantId);

        if (customerEmail != null && !customerEmail.isBlank()) {
            builder.setCustomerEmail(customerEmail);
        }

        try {
            com.stripe.model.checkout.Session session = com.stripe.model.checkout.Session.create(builder.build());
            return new CheckoutResult(
                    plan.code(),
                    session.getId(),
                    session.getUrl(),
                    "STANDARD".equals(plan.code()) ? "PREMIUM" : "STANDARD"
            );
        } catch (StripeException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Stripe checkout session creation failed.", exception);
        }
    }

    public PortalResult createPortalSession(String customerId, String returnUrl) {
        if (customerId == null || customerId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "customerId is required.");
        }
        ensureStripeConfigured();

        Stripe.apiKey = resolveStripeSecretKey();

        try {
            com.stripe.model.billingportal.Session session = com.stripe.model.billingportal.Session.create(
                    com.stripe.param.billingportal.SessionCreateParams.builder()
                            .setCustomer(customerId)
                            .setReturnUrl(returnUrl == null || returnUrl.isBlank()
                                    ? properties.getCheckout().getPortalReturnUrl()
                                    : returnUrl)
                            .build()
            );
            return new PortalResult(session.getId(), session.getUrl());
        } catch (StripeException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Stripe billing portal session creation failed.", exception);
        }
    }

    private void ensureStripeConfigured() {
        if (resolveStripeSecretKey().isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Stripe is not configured.");
        }
    }

    private String resolveStripeSecretKey() {
        String configuredKey = properties.getStripe().getSecretKey();
        if (configuredKey != null && !configuredKey.isBlank()) {
            return configuredKey.trim();
        }

        Path envFile = Path.of(".env.local");
        if (!Files.exists(envFile)) {
            return "";
        }

        try {
            return Files.readAllLines(envFile).stream()
                    .map(String::trim)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                    .filter(line -> line.startsWith("STRIPE_SECRET_KEY="))
                    .map(line -> line.substring("STRIPE_SECRET_KEY=".length()).trim())
                    .findFirst()
                    .orElse("");
        } catch (IOException exception) {
            return "";
        }
    }

    public record CheckoutResult(
            String planCode,
            String sessionId,
            String stripeCheckoutUrl,
            String upsellSuggestion
    ) {
    }

    public record PortalResult(
            String sessionId,
            String url
    ) {
    }
}
