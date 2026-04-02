package com.profitambu.payment.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.payment")
public class PaymentProperties {

    private final Checkout checkout = new Checkout();
    private final Stripe stripe = new Stripe();

    public Checkout getCheckout() {
        return checkout;
    }

    public Stripe getStripe() {
        return stripe;
    }

    public static class Checkout {
        private String successUrl;
        private String cancelUrl;
        private String portalReturnUrl;
        private String sepaSuccessUrl;
        private String sepaCancelUrl;
        private String currency = "eur";

        public String getSuccessUrl() {
            return successUrl;
        }

        public void setSuccessUrl(String successUrl) {
            this.successUrl = successUrl;
        }

        public String getCancelUrl() {
            return cancelUrl;
        }

        public void setCancelUrl(String cancelUrl) {
            this.cancelUrl = cancelUrl;
        }

        public String getPortalReturnUrl() {
            return portalReturnUrl;
        }

        public void setPortalReturnUrl(String portalReturnUrl) {
            this.portalReturnUrl = portalReturnUrl;
        }

        public String getSepaSuccessUrl() {
            return sepaSuccessUrl;
        }

        public void setSepaSuccessUrl(String sepaSuccessUrl) {
            this.sepaSuccessUrl = sepaSuccessUrl;
        }

        public String getSepaCancelUrl() {
            return sepaCancelUrl;
        }

        public void setSepaCancelUrl(String sepaCancelUrl) {
            this.sepaCancelUrl = sepaCancelUrl;
        }

        public String getCurrency() {
            return currency;
        }

        public void setCurrency(String currency) {
            this.currency = currency;
        }
    }

    public static class Stripe {
        private String secretKey;
        private String webhookSecret;

        public String getSecretKey() {
            return secretKey;
        }

        public void setSecretKey(String secretKey) {
            this.secretKey = secretKey;
        }

        public String getWebhookSecret() {
            return webhookSecret;
        }

        public void setWebhookSecret(String webhookSecret) {
            this.webhookSecret = webhookSecret;
        }
    }
}
