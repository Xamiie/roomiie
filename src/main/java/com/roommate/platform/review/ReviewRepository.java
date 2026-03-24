package com.roommate.platform.review;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ReviewRepository extends JpaRepository<Review, UUID> {
    Page<Review> findByRevieweeId(UUID revieweeId, Pageable pageable);
    Optional<Review> findByReviewerIdAndRevieweeId(UUID reviewerId, UUID revieweeId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.revieweeId = :revieweeId")
    Double getAverageRatingForUser(@Param("revieweeId") UUID revieweeId);
}
