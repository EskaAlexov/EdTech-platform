package com.edtech.api.dto;

import java.time.LocalDateTime;

public record StudentResponse(Long id, String fullName, String email, LocalDateTime createdAt) {}
