package com.profitambu.auth.web;

import com.profitambu.auth.web.dto.LoginRequest;
import com.profitambu.auth.web.dto.LoginResponse;
import com.profitambu.auth.web.dto.SignupRequest;
import com.profitambu.common.events.SubscriptionActivatedEvent;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final SecretKey secretKey;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String loginEmail;
    private final String loginPassword;
    private final String loginTenantId;
    private final String loginPlanCode;

    public AuthController(
            @Value("${app.jwt.secret:}") String jwtSecret,
            @Value("${app.auth.login.email:}") String loginEmail,
            @Value("${app.auth.login.password:}") String loginPassword,
            @Value("${app.auth.login.tenant-id:tenant-demo}") String loginTenantId,
            @Value("${app.auth.login.plan-code:STANDARD}") String loginPlanCode,
            KafkaTemplate<String, Object> kafkaTemplate
    ) {
        String resolvedJwtSecret = resolveJwtSecret(jwtSecret);
        validateJwtSecret(resolvedJwtSecret);
        this.secretKey = Keys.hmacShaKeyFor(resolvedJwtSecret.getBytes(StandardCharsets.UTF_8));
        this.kafkaTemplate = kafkaTemplate;
        this.loginEmail = loginEmail;
        this.loginPassword = loginPassword;
        this.loginTenantId = loginTenantId;
        this.loginPlanCode = loginPlanCode;
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public LoginResponse signup(@Valid @RequestBody SignupRequest request) {
        String tenantId = UUID.randomUUID().toString();
        kafkaTemplate.send("subscription.activated", tenantId, new SubscriptionActivatedEvent(
                tenantId,
                request.planCode(),
                true,
                Instant.now()
        ));
        return new LoginResponse(tokenFor(request.email(), tenantId, request.planCode()), tenantId, request.planCode());
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        if (!secureEquals(loginEmail, request.email()) || !secureEquals(loginPassword, request.password())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        return new LoginResponse(tokenFor(request.email(), loginTenantId, loginPlanCode), loginTenantId, loginPlanCode);
    }

    private String tokenFor(String email, String tenantId, String planCode) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(email)
                .claims(Map.of("tenant", tenantId, "plan", planCode, "roles", List.of("ROLE_OWNER")))
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(86400)))
                .signWith(secretKey)
                .compact();
    }

    private static void validateJwtSecret(String jwtSecret) {
        if (jwtSecret == null || jwtSecret.isBlank() || "profit-ambu-jwt-secret-profit-ambu-jwt-secret".equals(jwtSecret)) {
            throw new IllegalStateException("JWT_SECRET must be configured with a non-default value");
        }
    }

    private static String resolveJwtSecret(String jwtSecret) {
        if (jwtSecret != null && !jwtSecret.isBlank()) {
            return jwtSecret;
        }

        Path envFile = Path.of(".env.local");
        if (!Files.exists(envFile)) {
            return jwtSecret;
        }

        try {
            return Files.readAllLines(envFile).stream()
                    .map(String::trim)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                    .filter(line -> line.startsWith("JWT_SECRET="))
                    .map(line -> line.substring("JWT_SECRET=".length()).trim())
                    .findFirst()
                    .orElse(jwtSecret);
        } catch (IOException exception) {
            return jwtSecret;
        }
    }

    private static boolean secureEquals(String expected, String actual) {
        return MessageDigest.isEqual(normalize(expected).getBytes(StandardCharsets.UTF_8), normalize(actual).getBytes(StandardCharsets.UTF_8));
    }

    private static String normalize(String value) {
        return value == null ? "" : value;
    }
}
