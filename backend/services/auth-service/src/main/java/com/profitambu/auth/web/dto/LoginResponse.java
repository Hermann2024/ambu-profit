package com.profitambu.auth.web.dto;

public record LoginResponse(String accessToken, String tenantId, String planCode) {
}
