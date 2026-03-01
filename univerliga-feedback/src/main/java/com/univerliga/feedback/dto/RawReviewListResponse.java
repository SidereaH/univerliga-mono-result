package com.univerliga.feedback.dto;

import java.util.List;

public record RawReviewListResponse(List<RawReviewResponse> items, PageDto page) {
}
