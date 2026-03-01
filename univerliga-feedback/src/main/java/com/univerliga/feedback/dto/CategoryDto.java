package com.univerliga.feedback.dto;

import java.util.List;

public record CategoryDto(String id, String name, boolean active, List<SubcategoryDto> subcategories) {
}
