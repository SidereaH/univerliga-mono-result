package com.univerliga.feedback.messaging;

import java.time.OffsetDateTime;

public record FeedbackEventEnvelope(
        String eventId,
        FeedbackEventType type,
        OffsetDateTime occurredAt,
        String source,
        FeedbackEventPayload payload
) {
}
