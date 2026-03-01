package com.univerliga.feedback.dto;

import java.util.List;

public record ReviewListResponse(List<ReviewResponse> items, PageDto page) {
}
