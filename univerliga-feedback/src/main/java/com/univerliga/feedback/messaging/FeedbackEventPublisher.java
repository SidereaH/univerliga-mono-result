package com.univerliga.feedback.messaging;

import com.univerliga.feedback.config.MessagingProperties;
import com.univerliga.feedback.model.Review;
import com.univerliga.feedback.model.Subcategory;
import com.univerliga.feedback.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class FeedbackEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final MessagingProperties messagingProperties;

    public void publishCreated(Review review, CurrentUser actor) {
        publish(FeedbackEventType.FeedbackCreated, review, actor);
    }

    public void publishUpdated(Review review, CurrentUser actor) {
        publish(FeedbackEventType.FeedbackUpdated, review, actor);
    }

    public void publishDeleted(Review review, CurrentUser actor) {
        publish(FeedbackEventType.FeedbackDeleted, review, actor);
    }

    private void publish(FeedbackEventType type, Review review, CurrentUser actor) {
        if (!messagingProperties.enabled()) {
            return;
        }

        Subcategory primaryTag = review.getTags().stream()
                .sorted(Comparator.comparing(Subcategory::getId))
                .findFirst()
                .orElse(null);

        FeedbackEventPayload payload = new FeedbackEventPayload(
                review.getId(),
                review.getAuthorPersonId(),
                review.getTargetPersonId(),
                review.getTargetPersonId(),
                actor.departmentId(),
                actor.teamId(),
                primaryTag == null ? "cat_unknown" : primaryTag.getCategory().getId(),
                primaryTag == null ? "Unknown" : primaryTag.getCategory().getName(),
                primaryTag == null ? "sub_unknown" : primaryTag.getId(),
                primaryTag == null ? "Unknown" : primaryTag.getName(),
                review.getRating(),
                resolveFeedbackDate(review)
        );

        FeedbackEventEnvelope envelope = new FeedbackEventEnvelope(
                UUID.randomUUID().toString(),
                type,
                OffsetDateTime.now(),
                "feedback-service",
                payload
        );

        rabbitTemplate.convertAndSend(messagingProperties.exchange(), type.routingKey(), envelope);
        log.info("Published feedback event type={} reviewId={} routingKey={}", type.name(), review.getId(), type.routingKey());
    }

    private LocalDate resolveFeedbackDate(Review review) {
        if (review.getUpdatedAt() != null) {
            return review.getUpdatedAt().toLocalDate();
        }
        if (review.getCreatedAt() != null) {
            return review.getCreatedAt().toLocalDate();
        }
        return LocalDate.now();
    }
}
