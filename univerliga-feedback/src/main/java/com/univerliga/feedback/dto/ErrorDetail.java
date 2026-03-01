package com.univerliga.feedback.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Error detail")
public record ErrorDetail(
        String field,
        String issue,
        String existingReviewId
) {
}
