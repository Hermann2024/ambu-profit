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

        public String getCurrency() {
            return currency;
        }

        public void setCurrency(String currency) {
            this.currency = currency;
        }
    }

    public static class Stripe {
        private String secretKey;

        public String getSecretKey() {
            return secretKey;
        }

        public void setSecretKey(String secretKey) {
            this.secretKey = secretKey;
        }
    }
}
