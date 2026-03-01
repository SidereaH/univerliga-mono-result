package com.univerliga.feedback.dto;

import com.univerliga.feedback.model.Sentiment;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdateReviewRequest(
        @Min(1) @Max(5) Integer rating,
        Sentiment sentiment,
        @NotEmpty @Size(min = 1, max = 3) List<@jakarta.validation.constraints.NotBlank String> tagIds,
        @Size(max = 2000) String comment
) {
}
