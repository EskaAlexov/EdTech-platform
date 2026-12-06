package com.edtech.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record StudentRequest(
        @NotBlank(message = "Full name is required") String fullName,
        @NotBlank @Email(message = "Valid email is required") String email
) {}
