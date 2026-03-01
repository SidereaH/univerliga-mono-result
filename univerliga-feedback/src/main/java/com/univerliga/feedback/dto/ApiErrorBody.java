package com.univerliga.feedback.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Error payload")
public record ApiErrorBody(
        String code,
        String message,
        List<ErrorDetail> details,
        String requestId
) {
}
