package com.univerliga.feedback.dto;

public record UpdateSubcategoryRequest(
        String name,
        Boolean active
) {
}
