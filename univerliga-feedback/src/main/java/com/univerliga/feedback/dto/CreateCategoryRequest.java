package com.univerliga.feedback.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateCategoryRequest(
        @NotBlank String id,
        @NotBlank String name,
        boolean active
) {
}
