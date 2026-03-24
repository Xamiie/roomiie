package com.roommate.platform.review;

import com.roommate.platform.user.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping("/{revieweeId}")
    public ResponseEntity<Review> submitReview(
            @AuthenticationPrincipal CustomUserDetailsService.CustomUserDetails userDetails,
            @PathVariable UUID revieweeId,
            @RequestParam Integer rating,
            @RequestParam(required = false) String comment) {
        Review review = reviewService.addReview(userDetails.getId(), revieweeId, rating, comment);
        return ResponseEntity.status(HttpStatus.CREATED).body(review);
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<Page<Review>> getUserReviews(
            @PathVariable UUID userId,
            Pageable pageable) {
        return ResponseEntity.ok(reviewService.getReviewsForUser(userId, pageable));
    }

    @GetMapping("/users/{userId}/average")
    public ResponseEntity<Double> getAverageRating(@PathVariable UUID userId) {
        Double avg = reviewService.getAverageRating(userId);
        return ResponseEntity.ok(avg != null ? avg : 0.0);
    }
}
