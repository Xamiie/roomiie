package com.roommate.platform.review;

import com.roommate.platform.common.error.ValidationException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;

    @Transactional
    public Review addReview(UUID reviewerId, UUID revieweeId, Integer rating, String comment) {
        if (reviewerId.equals(revieweeId)) {
            throw new ValidationException("VAL_003", "You cannot review yourself");
        }

        if (rating < 1 || rating > 5) {
            throw new ValidationException("VAL_004", "Rating must be between 1 and 5");
        }

        Review review = reviewRepository.findByReviewerIdAndRevieweeId(reviewerId, revieweeId)
                .map(existing -> {
                    existing.setRating(rating);
                    existing.setComment(comment);
                    existing.setUpdatedAt(OffsetDateTime.now());
                    return existing;
                })
                .orElse(Review.builder()
                        .reviewerId(reviewerId)
                        .revieweeId(revieweeId)
                        .rating(rating)
                        .comment(comment)
                        .build());

        return reviewRepository.save(review);
    }

    @Transactional(readOnly = true)
    public Page<Review> getReviewsForUser(UUID revieweeId, Pageable pageable) {
        return reviewRepository.findByRevieweeId(revieweeId, pageable);
    }

    @Transactional(readOnly = true)
    public Double getAverageRating(UUID revieweeId) {
        return reviewRepository.getAverageRatingForUser(revieweeId);
    }
}
