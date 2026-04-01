package com.profitambu.cpam.web;

import com.profitambu.cpam.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/cpam/auth")
public class AuthController {

    private final JwtTokenProvider jwtTokenProvider;
    private final String loginUserId;
    private final String loginPassword;
    private final String loginTenantId;

    public AuthController(
            JwtTokenProvider jwtTokenProvider,
            @Value("${app.cpam.auth.user-id:}") String loginUserId,
            @Value("${app.cpam.auth.password:}") String loginPassword,
            @Value("${app.cpam.auth.tenant-id:}") String loginTenantId
    ) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.loginUserId = loginUserId;
        this.loginPassword = loginPassword;
        this.loginTenantId = loginTenantId;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @RequestParam String userId,
            @RequestParam String tenantId,
            @RequestParam String password
    ) {
        if (!secureEquals(loginUserId, userId) || !secureEquals(loginTenantId, tenantId) || !secureEquals(loginPassword, password)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        String token = jwtTokenProvider.generateToken(userId, tenantId);
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("userId", userId);
        response.put("tenantId", tenantId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/validate")
    public ResponseEntity<Map<String, Object>> validateToken(@RequestHeader("Authorization") String bearerToken) {
        if (bearerToken.startsWith("Bearer ")) {
            String token = bearerToken.substring(7);
            boolean valid = jwtTokenProvider.validateToken(token);
            String userId = valid ? jwtTokenProvider.getUserIdFromToken(token) : null;
            String tenantId = valid ? jwtTokenProvider.getTenantIdFromToken(token) : null;

            Map<String, Object> response = new HashMap<>();
            response.put("valid", valid);
            response.put("userId", userId);
            response.put("tenantId", tenantId);
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.badRequest().build();
    }

    private static boolean secureEquals(String expected, String actual) {
        return MessageDigest.isEqual(normalize(expected).getBytes(StandardCharsets.UTF_8), normalize(actual).getBytes(StandardCharsets.UTF_8));
    }

    private static String normalize(String value) {
        return value == null ? "" : value;
    }
}
