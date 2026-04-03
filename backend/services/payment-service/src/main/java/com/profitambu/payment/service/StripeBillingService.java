package com.profitambu.payment.service;

import com.profitambu.payment.config.PaymentProperties;
import com.profitambu.payment.domain.PlanCatalog;
import com.profitambu.payment.domain.PlanCatalog.PlanDefinition;
import com.stripe.Stripe;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Customer;
import com.stripe.model.Event;
import com.stripe.model.Invoice;
import com.stripe.model.PaymentMethod;
import com.stripe.model.SetupIntent;
import com.stripe.model.Subscription;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.CustomerUpdateParams;
import com.stripe.param.SubscriptionRetrieveParams;
import com.stripe.param.SubscriptionUpdateParams;
import com.stripe.param.checkout.SessionCreateParams;
import com.stripe.param.checkout.SessionRetrieveParams;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;

@Service
public class StripeBillingService {

    private static final String DEFAULT_TENANT_ID = "tenant-demo";
    private static final String FLOW_CARD_THEN_SEPA = "card_then_sepa";
    private static final String METADATA_PLAN_CODE = "planCode";
    private static final String METADATA_TENANT_ID = "tenantId";
    private static final String METADATA_SUBSCRIPTION_ID = "subscriptionId";
    private static final String METADATA_CUSTOMER_ID = "customerId";
    private static final String METADATA_PENDING_SEPA_PAYMENT_METHOD_ID = "pendingSepaPaymentMethodId";
    private static final String METADATA_RENEWAL_PAYMENT_FLOW = "renewalPaymentFlow";
    private static final String MANDATE_STATUS_CARD_REQUIRED = "card_required";
    private static final String MANDATE_STATUS_PENDING_FIRST_CARD_PAYMENT = "pending_first_card_payment";
    private static final String MANDATE_STATUS_ACTIVE = "active";

    private final PaymentProperties properties;

    public StripeBillingService(PaymentProperties properties) {
        this.properties = properties;
    }

    public CheckoutResult createCheckoutSession(String planCode, String customerEmail, String tenantId) {
        PlanDefinition plan = PlanCatalog.byCode(planCode);
        if (plan == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown plan code.");
        }
        configureStripe();

        SessionCreateParams.Builder builder = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.SUBSCRIPTION)
                .setSuccessUrl(properties.getCheckout().getSuccessUrl())
                .setCancelUrl(properties.getCheckout().getCancelUrl())
                .addPaymentMethodType(SessionCreateParams.PaymentMethodType.CARD)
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
                                                                .putMetadata(METADATA_PLAN_CODE, plan.code())
                                                                .build()
                                                )
                                                .build()
                                )
                                .build()
                )
                .setSubscriptionData(
                        SessionCreateParams.SubscriptionData.builder()
                                .setTrialPeriodDays((long) plan.trialDays())
                                .putMetadata(METADATA_PLAN_CODE, plan.code())
                                .putMetadata(METADATA_TENANT_ID, normalizeTenantId(tenantId))
                                .putMetadata(METADATA_RENEWAL_PAYMENT_FLOW, FLOW_CARD_THEN_SEPA)
                                .build()
                )
                .putMetadata(METADATA_PLAN_CODE, plan.code())
                .putMetadata(METADATA_TENANT_ID, normalizeTenantId(tenantId))
                .putMetadata(METADATA_RENEWAL_PAYMENT_FLOW, FLOW_CARD_THEN_SEPA);

        if (customerEmail != null && !customerEmail.isBlank()) {
            builder.setCustomerEmail(customerEmail);
        }

        try {
            Session session = Session.create(builder.build());
            return new CheckoutResult(
                    plan.code(),
                    session.getId(),
                    session.getUrl(),
                    "STANDARD".equals(plan.code()) ? "PREMIUM" : "STANDARD",
                    "card_only_initial_checkout"
            );
        } catch (StripeException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Stripe checkout session creation failed.", exception);
        }
    }

    public CheckoutSessionStatus getCheckoutSessionStatus(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "sessionId is required.");
        }
        configureStripe();

        try {
            Session session = Session.retrieve(
                    sessionId,
                    SessionRetrieveParams.builder()
                            .addExpand("subscription")
                            .build(),
                    null
            );

            String customerId = trimToNull(session.getCustomer());
            String subscriptionId = trimToNull(session.getSubscription());
            Subscription subscription = subscriptionId == null ? null : retrieveSubscription(subscriptionId);
            String sepaMandateStatus = subscription == null ? MANDATE_STATUS_CARD_REQUIRED : resolveSepaMandateStatus(subscription);

            return new CheckoutSessionStatus(
                    session.getId(),
                    stringValue(session.getStatus()),
                    stringValue(session.getPaymentStatus()),
                    customerId,
                    subscriptionId,
                    readMetadata(session.getMetadata(), METADATA_PLAN_CODE),
                    sepaMandateStatus,
                    "Configurez ensuite un mandat IBAN/SEPA pour les renouvellements."
            );
        } catch (StripeException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Stripe checkout session retrieval failed.", exception);
        }
    }

    public SepaSetupResult createSepaSetupSession(String customerId, String subscriptionId) {
        if (customerId == null || customerId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "customerId is required.");
        }
        if (subscriptionId == null || subscriptionId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "subscriptionId is required.");
        }
        configureStripe();

        try {
            Subscription subscription = retrieveSubscription(subscriptionId);
            validateSubscriptionOwnership(subscription, customerId);

            Session session = Session.create(
                    SessionCreateParams.builder()
                            .setMode(SessionCreateParams.Mode.SETUP)
                            .setCustomer(customerId)
                            .setSuccessUrl(properties.getCheckout().getSepaSuccessUrl())
                            .setCancelUrl(properties.getCheckout().getSepaCancelUrl())
                            .addPaymentMethodType(SessionCreateParams.PaymentMethodType.SEPA_DEBIT)
                            .putMetadata(METADATA_CUSTOMER_ID, customerId)
                            .putMetadata(METADATA_SUBSCRIPTION_ID, subscriptionId)
                            .putMetadata(METADATA_RENEWAL_PAYMENT_FLOW, FLOW_CARD_THEN_SEPA)
                            .build()
            );

            return new SepaSetupResult(
                    session.getId(),
                    session.getUrl(),
                    resolveSepaMandateStatus(subscription),
                    "Collecte IBAN/SEPA prete. Le premier paiement reste sur carte."
            );
        } catch (StripeException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Stripe SEPA setup session creation failed.", exception);
        }
    }

    public SepaActivationResult activateSepaForRenewals(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "sessionId is required.");
        }
        configureStripe();

        try {
            Session session = Session.retrieve(
                    sessionId,
                    SessionRetrieveParams.builder()
                            .addExpand("setup_intent")
                            .build(),
                    null
            );

            if (!SessionCreateParams.Mode.SETUP.name().equalsIgnoreCase(stringValue(session.getMode()))) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The provided session is not a SEPA setup session.");
            }

            String customerId = readMetadata(session.getMetadata(), METADATA_CUSTOMER_ID);
            String subscriptionId = readMetadata(session.getMetadata(), METADATA_SUBSCRIPTION_ID);
            if (customerId == null || subscriptionId == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "SEPA setup session metadata is incomplete.");
            }

            String setupIntentId = extractSetupIntentId(session);
            SetupIntent setupIntent = SetupIntent.retrieve(setupIntentId);
            String paymentMethodId = trimToNull(setupIntent.getPaymentMethod());
            if (paymentMethodId == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No SEPA payment method was attached to the setup session.");
            }

            Subscription subscription = retrieveSubscription(subscriptionId);
            validateSubscriptionOwnership(subscription, customerId);

            boolean switchedNow = shouldSwitchSepaImmediately(subscription);
            if (switchedNow) {
                applySepaForRenewals(customerId, subscriptionId, paymentMethodId);
            } else {
                storePendingSepaSwitch(subscriptionId, paymentMethodId);
            }

            return new SepaActivationResult(
                    customerId,
                    subscriptionId,
                    switchedNow ? MANDATE_STATUS_ACTIVE : MANDATE_STATUS_PENDING_FIRST_CARD_PAYMENT,
                    switchedNow,
                    switchedNow
                            ? "Les prochains renouvellements utiliseront l'IBAN/SEPA."
                            : "Mandat IBAN/SEPA enregistre. La bascule se fera juste apres le premier paiement carte."
            );
        } catch (StripeException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Stripe SEPA activation failed.", exception);
        }
    }

    public PortalResult createPortalSession(String customerId, String returnUrl) {
        if (customerId == null || customerId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "customerId is required.");
        }
        configureStripe();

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

    public WebhookResult handleStripeWebhook(String payload, String signatureHeader) {
        if (payload == null || payload.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Webhook payload is required.");
        }
        if (signatureHeader == null || signatureHeader.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stripe-Signature header is required.");
        }
        configureStripe();

        Event event;
        try {
            event = Webhook.constructEvent(payload, signatureHeader, resolveStripeWebhookSecret());
        } catch (SignatureVerificationException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stripe webhook signature verification failed.", exception);
        }

        try {
            if ("invoice.payment_succeeded".equals(event.getType())
                    && event.getDataObjectDeserializer().getObject().isPresent()) {
                Invoice invoice = (Invoice) event.getDataObjectDeserializer().getObject().get();
                maybeSwitchPendingSepaAfterFirstCardPayment(invoice);
            }
            return new WebhookResult(event.getId(), event.getType(), true);
        } catch (StripeException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Stripe webhook processing failed.", exception);
        }
    }

    private void maybeSwitchPendingSepaAfterFirstCardPayment(Invoice invoice) throws StripeException {
        String subscriptionId = invoice.getParent() == null || invoice.getParent().getSubscriptionDetails() == null
                ? null
                : trimToNull(invoice.getParent().getSubscriptionDetails().getSubscription());
        if (subscriptionId == null) {
            return;
        }

        Subscription subscription = retrieveSubscription(subscriptionId);
        String pendingSepaPaymentMethodId = readMetadata(subscription.getMetadata(), METADATA_PENDING_SEPA_PAYMENT_METHOD_ID);
        if (pendingSepaPaymentMethodId == null) {
            return;
        }

        String customerId = trimToNull(subscription.getCustomer());
        if (customerId == null) {
            return;
        }

        applySepaForRenewals(customerId, subscriptionId, pendingSepaPaymentMethodId);
    }

    private void storePendingSepaSwitch(String subscriptionId, String paymentMethodId) throws StripeException {
        Subscription.retrieve(subscriptionId).update(
                SubscriptionUpdateParams.builder()
                        .putMetadata(METADATA_PENDING_SEPA_PAYMENT_METHOD_ID, paymentMethodId)
                        .putMetadata(METADATA_RENEWAL_PAYMENT_FLOW, FLOW_CARD_THEN_SEPA)
                        .build()
        );
    }

    private void applySepaForRenewals(String customerId, String subscriptionId, String paymentMethodId) throws StripeException {
        PaymentMethod paymentMethod = PaymentMethod.retrieve(paymentMethodId);
        if (!"sepa_debit".equals(paymentMethod.getType())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The provided payment method is not a SEPA Direct Debit mandate.");
        }

        Customer.retrieve(customerId).update(
                CustomerUpdateParams.builder()
                        .setInvoiceSettings(
                                CustomerUpdateParams.InvoiceSettings.builder()
                                        .setDefaultPaymentMethod(paymentMethodId)
                                        .build()
                        )
                        .build()
        );

        Subscription.retrieve(subscriptionId).update(
                SubscriptionUpdateParams.builder()
                        .setDefaultPaymentMethod(paymentMethodId)
                        .setPaymentSettings(
                                SubscriptionUpdateParams.PaymentSettings.builder()
                                        .addPaymentMethodType(SubscriptionUpdateParams.PaymentSettings.PaymentMethodType.SEPA_DEBIT)
                                        .build()
                        )
                        .putMetadata(METADATA_PENDING_SEPA_PAYMENT_METHOD_ID, "")
                        .putMetadata(METADATA_RENEWAL_PAYMENT_FLOW, FLOW_CARD_THEN_SEPA)
                        .build()
        );
    }

    private Subscription retrieveSubscription(String subscriptionId) throws StripeException {
        return Subscription.retrieve(
                subscriptionId,
                SubscriptionRetrieveParams.builder()
                        .addExpand("default_payment_method")
                        .build(),
                null
        );
    }

    private String resolveSepaMandateStatus(Subscription subscription) {
        if ("sepa_debit".equals(resolveDefaultPaymentMethodType(subscription))) {
            return MANDATE_STATUS_ACTIVE;
        }
        if (readMetadata(subscription.getMetadata(), METADATA_PENDING_SEPA_PAYMENT_METHOD_ID) != null) {
            return MANDATE_STATUS_PENDING_FIRST_CARD_PAYMENT;
        }
        return MANDATE_STATUS_CARD_REQUIRED;
    }

    private String resolveDefaultPaymentMethodType(Subscription subscription) {
        PaymentMethod paymentMethod = subscription.getDefaultPaymentMethodObject();
        return paymentMethod == null ? "" : stringValue(paymentMethod.getType());
    }

    private boolean shouldSwitchSepaImmediately(Subscription subscription) {
        return !"trialing".equalsIgnoreCase(stringValue(subscription.getStatus()));
    }

    private void validateSubscriptionOwnership(Subscription subscription, String customerId) {
        String subscriptionCustomerId = trimToNull(subscription.getCustomer());
        if (subscriptionCustomerId == null || !subscriptionCustomerId.equals(customerId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The subscription does not belong to the provided customer.");
        }
    }

    private String extractSetupIntentId(Session session) {
        Object setupIntentValue = session.getSetupIntent();
        if (setupIntentValue instanceof String stringValue) {
            return stringValue;
        }
        if (setupIntentValue instanceof SetupIntent setupIntent) {
            return setupIntent.getId();
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No Stripe setup intent was found for this session.");
    }

    private void configureStripe() {
        Stripe.apiKey = resolveRequiredStripeValue(resolveStripeSecretKey(), "Stripe is not configured.");
    }

    private String resolveStripeSecretKey() {
        return resolvePropertyOrEnv(properties.getStripe().getSecretKey(), "STRIPE_SECRET_KEY");
    }

    private String resolveStripeWebhookSecret() {
        return resolveRequiredStripeValue(
                resolvePropertyOrEnv(properties.getStripe().getWebhookSecret(), "STRIPE_WEBHOOK_SECRET"),
                "Stripe webhook secret is not configured."
        );
    }

    private String resolvePropertyOrEnv(String configuredValue, String envKey) {
        if (configuredValue != null && !configuredValue.isBlank()) {
            return configuredValue.trim();
        }
        return readEnvValue(envKey);
    }

    private String readEnvValue(String envKey) {
        Path envFile = Path.of(".env.local");
        if (!Files.exists(envFile)) {
            return "";
        }

        try {
            return Files.readAllLines(envFile).stream()
                    .map(String::trim)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                    .filter(line -> line.startsWith(envKey + "="))
                    .map(line -> line.substring((envKey + "=").length()).trim())
                    .findFirst()
                    .orElse("");
        } catch (IOException exception) {
            return "";
        }
    }

    private String resolveRequiredStripeValue(String value, String errorMessage) {
        String normalizedValue = trimToNull(value);
        if (normalizedValue == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, errorMessage);
        }
        return normalizedValue;
    }

    private String normalizeTenantId(String tenantId) {
        return tenantId == null || tenantId.isBlank() ? DEFAULT_TENANT_ID : tenantId.trim();
    }

    private String readMetadata(Map<String, String> metadata, String key) {
        if (metadata == null) {
            return null;
        }
        return trimToNull(metadata.get(key));
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private String stringValue(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    public record CheckoutResult(
            String planCode,
            String sessionId,
            String stripeCheckoutUrl,
            String upsellSuggestion,
            String initialPaymentMethod
    ) {
    }

    public record CheckoutSessionStatus(
            String sessionId,
            String checkoutStatus,
            String paymentStatus,
            String customerId,
            String subscriptionId,
            String planCode,
            String sepaMandateStatus,
            String nextStepMessage
    ) {
    }

    public record SepaSetupResult(
            String sessionId,
            String stripeCheckoutUrl,
            String currentMandateStatus,
            String message
    ) {
    }

    public record SepaActivationResult(
            String customerId,
            String subscriptionId,
            String sepaMandateStatus,
            boolean switchedNow,
            String message
    ) {
    }

    public record PortalResult(
            String sessionId,
            String url
    ) {
    }

    public record WebhookResult(
            String eventId,
            String eventType,
            boolean processed
    ) {
    }
}
