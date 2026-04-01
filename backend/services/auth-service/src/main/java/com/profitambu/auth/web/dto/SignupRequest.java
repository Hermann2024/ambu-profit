package com.profitambu.auth.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record SignupRequest(
        @NotBlank String companyName,
        @Email String email,
        @NotBlank String password,
        @NotBlank String planCode
) {
}
