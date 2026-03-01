package com.univerliga.feedback.service;

import com.univerliga.feedback.dto.RawReviewResponse;
import com.univerliga.feedback.dto.ReviewResponse;
import com.univerliga.feedback.dto.VisibilityDto;
import com.univerliga.feedback.model.Review;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class ReviewMapper {

    public ReviewResponse toPublic(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getCreatedAt(),
                review.getUpdatedAt(),
                review.getTargetPersonId(),
                review.getContextType(),
                review.getContextRef(),
                review.getSentiment(),
                review.getRating(),
                review.getTags().stream().map(t -> t.getId()).sorted().toList(),
                review.getComment(),
                new VisibilityDto(true)
        );
    }

    public RawReviewResponse toRaw(Review review) {
        List<String> tagIds = review.getTags().stream()
                .map(t -> t.getId())
                .sorted(Comparator.naturalOrder())
                .toList();
        return new RawReviewResponse(
                review.getId(),
                review.getCreatedAt(),
                review.getUpdatedAt(),
                review.getAuthorPersonId(),
                review.getTargetPersonId(),
                review.getContextType(),
                review.getContextRef(),
                review.getSentiment(),
                review.getRating(),
                tagIds,
                review.getComment()
        );
    }
}
