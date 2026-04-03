package com.profitambu.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .cors(Customizer.withDefaults())
                .authorizeExchange(exchange -> exchange
                        .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .pathMatchers("/actuator/**", "/api/auth/**", "/api/cpam/auth/**").permitAll()
                        .pathMatchers(HttpMethod.GET, "/api/analytics/**", "/api/payments/plans", "/api/payments/checkout/session", "/api/users/prescribers", "/api/users/sales-opportunities", "/api/notifications/profit-alerts", "/api/ambulances", "/api/ambulances/stream").permitAll()
                        .pathMatchers(HttpMethod.POST, "/api/trips", "/api/trips/dispatch/evaluate", "/api/trips/simulate/profit", "/api/payments/checkout").permitAll()
                        .anyExchange().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
                .build();
    }

    @Bean
    ReactiveJwtDecoder jwtDecoder(@Value("${app.jwt.secret}") String secret) {
        String resolvedSecret = resolveJwtSecret(secret);
        validateJwtSecret(resolvedSecret);
        return NimbusReactiveJwtDecoder.withSecretKey(new SecretKeySpec(resolvedSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256")).build();
    }

    private static void validateJwtSecret(String secret) {
        if (secret == null || secret.isBlank() || "profit-ambu-jwt-secret-profit-ambu-jwt-secret".equals(secret)) {
            throw new IllegalStateException("JWT_SECRET must be configured with a non-default value");
        }
    }

    private static String resolveJwtSecret(String secret) {
        if (secret != null && !secret.isBlank()) {
            return secret;
        }

        Path envFile = Path.of(".env.local");
        if (!Files.exists(envFile)) {
            return secret;
        }

        try {
            return Files.readAllLines(envFile).stream()
                    .map(String::trim)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                    .filter(line -> line.startsWith("JWT_SECRET="))
                    .map(line -> line.substring("JWT_SECRET=".length()).trim())
                    .findFirst()
                    .orElse(secret);
        } catch (IOException exception) {
            return secret;
        }
    }
}
