package com.edtech.api.dto;

import java.time.LocalDateTime;

public record SubmissionResponse(Long id, Long studentId, String fileName, String s3Key, LocalDateTime submittedAt) {}
