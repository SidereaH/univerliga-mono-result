package com.univerliga.feedback.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Error response envelope")
public record ApiErrorResponse(
        ApiErrorBody error
) {
}
