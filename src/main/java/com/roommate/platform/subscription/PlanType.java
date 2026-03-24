package com.roommate.platform.subscription;

import java.util.Arrays;
import java.util.List;

public enum PlanType {
    FREE(List.of(
            "UNLIMITED_BROWSING",
            "BASIC_FILTERS",
            "MESSAGE_INITIATION_LIFETIME_5",
            "EXISTING_THREADS_REPLY",
            "CREATE_LISTING_1",
            "BASIC_COMPATIBILITY_SCORE",
            "VERIFICATION_FEE_FULL",
            "ADS_ENABLED"
    )),
    BASIC_PREMIUM(List.of(
            "UNLIMITED_BROWSING",
            "SAVED_SEARCHES",
            "FAVORITES",
            "BASIC_FILTERS",
            "UNLIMITED_MESSAGES",
            "CREATE_LISTING_3",
            "MONTHLY_BOOST_1",
            "VIEW_LAST_3_VIEWERS",
            "LIFESTYLE_FILTERS",
            "BASIC_INSIGHTS",
            "VERIFICATION_FEE_DISCOUNT",
            "REDUCED_ADS"
    )),
    PRO_VERIFIED(List.of(
            "UNLIMITED_BROWSING",
            "SAVED_SEARCHES",
            "FAVORITES",
            "PRIORITY_RANKING",
            "PRO_FILTERS", // lifestyle, pets, smoker, cleanliness
            "UNLIMITED_MESSAGES",
            "READ_RECEIPTS",
            "PRIORITY_INBOX",
            "EXPRESS_INTEREST",
            "CREATE_LISTING_UNLIMITED",
            "AUTO_RENEW_LISTING",
            "MONTHLY_BOOST_3",
            "FULL_VISIBILITY_VIEWERS",
            "FULL_AI_MATCHING",
            "WEEKLY_REPORTS",
            "FREE_VERIFICATION",
            "VERIFIED_BADGE",
            "NO_ADS"
    ));

    private final List<String> features;

    PlanType(List<String> features) {
        this.features = features;
    }

    public boolean hasFeature(String feature) {
        return features.contains(feature) ||
               // Hierarchical fallbacks
               (this == PRO_VERIFIED && BASIC_PREMIUM.features.contains(feature)) ||
               (this != FREE && FREE.features.contains(feature));
    }
}
