package com.univerliga.feedback.dto;

import com.univerliga.feedback.model.Polarity;

public record SubcategoryDto(String id, String name, Polarity polarity, boolean active) {
}
