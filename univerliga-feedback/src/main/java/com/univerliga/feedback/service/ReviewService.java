package com.univerliga.feedback.service;

import com.univerliga.feedback.dto.CreateReviewRequest;
import com.univerliga.feedback.dto.DeleteResponse;
import com.univerliga.feedback.dto.ErrorDetail;
import com.univerliga.feedback.dto.RawReviewListResponse;
import com.univerliga.feedback.dto.RawReviewResponse;
import com.univerliga.feedback.dto.ReviewListResponse;
import com.univerliga.feedback.dto.ReviewResponse;
import com.univerliga.feedback.dto.UpdateReviewRequest;
import com.univerliga.feedback.error.ApiException;
import com.univerliga.feedback.messaging.FeedbackEventPublisher;
import com.univerliga.feedback.model.ContextType;
import com.univerliga.feedback.model.Polarity;
import com.univerliga.feedback.model.Review;
import com.univerliga.feedback.model.Sentiment;
import com.univerliga.feedback.model.Subcategory;
import com.univerliga.feedback.repository.ReviewRepository;
import com.univerliga.feedback.repository.SubcategoryRepository;
import com.univerliga.feedback.security.CurrentUser;
import com.univerliga.feedback.security.CurrentUserProvider;
import com.univerliga.feedback.util.PageUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final SubcategoryRepository subcategoryRepository;
    private final CurrentUserProvider currentUserProvider;
    private final ReviewMapper reviewMapper;
    private final FeedbackEventPublisher eventPublisher;

    public ReviewService(ReviewRepository reviewRepository,
                         SubcategoryRepository subcategoryRepository,
                         CurrentUserProvider currentUserProvider,
                         ReviewMapper reviewMapper,
                         FeedbackEventPublisher eventPublisher) {
        this.reviewRepository = reviewRepository;
        this.subcategoryRepository = subcategoryRepository;
        this.currentUserProvider = currentUserProvider;
        this.reviewMapper = reviewMapper;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public ReviewResponse create(CreateReviewRequest request) {
        CurrentUser user = currentUserProvider.get();
        reviewRepository.findByAuthorPersonIdAndTargetPersonIdAndContextTypeAndContextRefAndDeletedFalse(
                        user.personId(), request.targetPersonId(), request.contextType(), request.contextRef())
                .ifPresent(existing -> {
                    throw duplicate(existing.getId());
                });

        List<Subcategory> tags = validateAndLoadTags(request.tagIds());
        Sentiment sentiment = resolveSentiment(request.sentiment(), request.rating(), tags);

        OffsetDateTime now = OffsetDateTime.now();
        Review review = new Review();
        review.setId("rev_" + UUID.randomUUID());
        review.setCreatedAt(now);
        review.setUpdatedAt(now);
        review.setAuthorPersonId(user.personId());
        review.setTargetPersonId(request.targetPersonId());
        review.setContextType(request.contextType());
        review.setContextRef(request.contextRef());
        review.setRating(request.rating());
        review.setSentiment(sentiment);
        review.setComment(request.comment());
        review.setTags(new HashSet<>(tags));

        Review saved = reviewRepository.save(review);
        eventPublisher.publishCreated(saved, user);
        return reviewMapper.toPublic(saved);
    }

    @Transactional
    public ReviewResponse update(String reviewId, UpdateReviewRequest request) {
        CurrentUser user = currentUserProvider.get();
        Review review = reviewRepository.findByIdAndDeletedFalse(reviewId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "REVIEW_NOT_FOUND", "Review not found"));

        boolean isPrivileged = user.hasRole("ROLE_ADMIN") || user.hasRole("ROLE_HR");
        if (!isPrivileged && !review.getAuthorPersonId().equals(user.personId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Can update only own review");
        }

        List<Subcategory> tags = validateAndLoadTags(request.tagIds());
        Sentiment sentiment = resolveSentiment(request.sentiment(), request.rating(), tags);

        review.setRating(request.rating());
        review.setSentiment(sentiment);
        review.setComment(request.comment());
        review.setTags(new HashSet<>(tags));
        review.setUpdatedAt(OffsetDateTime.now());

        Review saved = reviewRepository.save(review);
        eventPublisher.publishUpdated(saved, user);
        return reviewMapper.toPublic(saved);
    }

    @Transactional(readOnly = true)
    public ReviewListResponse my(ContextType contextType, String contextRef, Integer page, Integer size) {
        CurrentUser user = currentUserProvider.get();
        Pageable pageable = PageUtil.toPageable(page, size);
        Page<Review> results = reviewRepository.findMy(user.personId(), contextType, contextRef, pageable);
        List<ReviewResponse> items = results.getContent().stream().map(reviewMapper::toPublic).toList();
        return new ReviewListResponse(items, PageUtil.toPageDto(results));
    }

    @Transactional(readOnly = true)
    public ReviewListResponse inbox(ContextType contextType, String contextRef, String targetPersonId, Integer page, Integer size) {
        CurrentUser user = currentUserProvider.get();
        String resolvedTarget = resolveInboxTarget(user, targetPersonId);
        Pageable pageable = PageUtil.toPageable(page, size);
        Page<Review> results = reviewRepository.findInbox(resolvedTarget, contextType, contextRef, pageable);
        List<ReviewResponse> items = results.getContent().stream().map(reviewMapper::toPublic).toList();
        return new ReviewListResponse(items, PageUtil.toPageDto(results));
    }

    @Transactional(readOnly = true)
    public RawReviewListResponse raw(ContextType contextType,
                                     String contextRef,
                                     String targetPersonId,
                                     String authorPersonId,
                                     Integer page,
                                     Integer size) {
        Pageable pageable = PageUtil.toPageable(page, size);
        Page<Review> results = reviewRepository.findRaw(targetPersonId, authorPersonId, contextType, contextRef, pageable);
        List<RawReviewResponse> items = results.getContent().stream().map(reviewMapper::toRaw).toList();
        return new RawReviewListResponse(items, PageUtil.toPageDto(results));
    }

    @Transactional
    public DeleteResponse delete(String reviewId) {
        CurrentUser user = currentUserProvider.get();
        Review review = reviewRepository.findByIdAndDeletedFalse(reviewId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "REVIEW_NOT_FOUND", "Review not found"));
        review.setDeleted(true);
        review.setUpdatedAt(OffsetDateTime.now());
        Review saved = reviewRepository.save(review);
        eventPublisher.publishDeleted(saved, user);
        return new DeleteResponse(true);
    }

    private String resolveInboxTarget(CurrentUser user, String targetPersonId) {
        if (user.hasRole("ROLE_EMPLOYEE")) {
            return user.personId();
        }
        if (user.hasRole("ROLE_MANAGER")) {
            return targetPersonId;
        }
        return targetPersonId;
    }

    private List<Subcategory> validateAndLoadTags(List<String> tagIds) {
        if (tagIds == null || tagIds.size() < 1 || tagIds.size() > 3) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "tagIds must contain 1..3 items");
        }
        List<Subcategory> tags = subcategoryRepository.findByIdInAndActiveTrue(tagIds);
        Set<String> loadedIds = tags.stream().map(Subcategory::getId).collect(java.util.stream.Collectors.toSet());
        if (loadedIds.size() != tagIds.size() || !loadedIds.containsAll(tagIds)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "All tagIds must exist and be active");
        }
        return tags;
    }

    private Sentiment resolveSentiment(Sentiment explicitSentiment, Integer rating, List<Subcategory> tags) {
        if (explicitSentiment != null) {
            return explicitSentiment;
        }
        if (rating != null) {
            if (rating >= 4) {
                return Sentiment.POSITIVE;
            }
            if (rating <= 2) {
                return Sentiment.NEGATIVE;
            }
            throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "rating 3 requires explicit sentiment");
        }

        long positiveCount = tags.stream().filter(t -> t.getPolarity() == Polarity.POSITIVE).count();
        long negativeCount = tags.stream().filter(t -> t.getPolarity() == Polarity.NEGATIVE).count();

        if (positiveCount == tags.size()) {
            return Sentiment.POSITIVE;
        }
        if (negativeCount == tags.size()) {
            return Sentiment.NEGATIVE;
        }
        throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Mixed polarities require explicit sentiment");
    }

    private ApiException duplicate(String reviewId) {
        return new ApiException(
                HttpStatus.CONFLICT,
                "DUPLICATE_REVIEW",
                "Review already exists for this context",
                List.of(new ErrorDetail("contextRef", "duplicate", reviewId))
        );
    }
}
