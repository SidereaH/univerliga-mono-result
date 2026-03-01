package com.univerliga.feedback.dto;

import com.univerliga.feedback.model.Polarity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateSubcategoryRequest(
        @NotBlank String id,
        @NotBlank String name,
        @NotNull Polarity polarity,
        boolean active
) {
}
