package com.univerliga.feedback.dto;

import com.univerliga.feedback.model.ContextType;
import com.univerliga.feedback.model.Sentiment;

import java.time.OffsetDateTime;
import java.util.List;

public record ReviewResponse(
        String id,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        String targetPersonId,
        ContextType contextType,
        String contextRef,
        Sentiment sentiment,
        Integer rating,
        List<String> tagIds,
        String comment,
        VisibilityDto visibility
) {
}
