package com.roommate.platform.matching;

import com.roommate.platform.review.ReviewService;
import com.roommate.platform.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MatchingEngineService {

    private final UserRepository userRepository;
    private final ReviewService reviewService;

    /**
     * Core AI and Preference-based Compatibility Engine.
     * Calculates a weighted score between two users.
     */
    public double calculateCompatibilityScore(UUID seekerId, UUID hostId) {
        double baseScore = 50.0;

        // 1. Behavioral scoring (e.g., based on host's reviews)
        Double avgRating = reviewService.getAverageRating(hostId);
        if (avgRating != null) {
            // Add up to 20 points based on a 5-star review average
            baseScore += (avgRating / 5.0) * 20.0;
        } else {
            // Neutral bump for unreviewed users
            baseScore += 10.0;
        }

        // 2. Preference-based matching & Weighted Compatibility
        // (In a full implementation, fetch UserPreferences and calculate vector distances or strict overlaps)
        // Here we simulate an overlap score.
        double preferenceOverlap = simulatePreferenceOverlap(seekerId, hostId);
        baseScore += preferenceOverlap * 30.0; // max 30 points from preferences

        // Cap at 100
        return Math.min(baseScore, 100.0);
    }

    private double simulatePreferenceOverlap(UUID userA, UUID userB) {
        // Placeholder for real logic comparing smoking, pets, sleeping habits, etc.
        // Returns a value between 0.0 and 1.0
        return 0.85;
    }
}
