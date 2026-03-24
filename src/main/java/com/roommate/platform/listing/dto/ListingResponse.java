package com.roommate.platform.listing.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ListingResponse(
        UUID id,
        UUID userId,
        String title,
        String description,
        Long priceInMinorUnits,
        String country,
        String currency,
        String city,
        boolean isActive,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        String imageUrl
) {}
