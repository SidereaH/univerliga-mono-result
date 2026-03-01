package com.univerliga.feedback.dto;

public record PageDto(int page, int size, long totalItems, int totalPages) {
}
