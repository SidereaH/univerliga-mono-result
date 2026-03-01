package com.univerliga.feedback.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Success response envelope")
public record ApiResponse<T>(
        T data,
        ApiMeta meta
) {
}
