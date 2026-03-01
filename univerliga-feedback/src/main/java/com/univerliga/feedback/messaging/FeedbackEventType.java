package com.univerliga.feedback.messaging;

public enum FeedbackEventType {
    FeedbackCreated("feedback.review.created"),
    FeedbackUpdated("feedback.review.updated"),
    FeedbackDeleted("feedback.review.deleted");

    private final String routingKey;

    FeedbackEventType(String routingKey) {
        this.routingKey = routingKey;
    }

    public String routingKey() {
        return routingKey;
    }
}
