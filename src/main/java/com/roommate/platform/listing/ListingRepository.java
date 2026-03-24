package com.roommate.platform.listing;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface ListingRepository extends JpaRepository<Listing, UUID> {
    Page<Listing> findByCountryAndIsActiveTrue(String country, Pageable pageable);
    Page<Listing> findByUserId(UUID userId, Pageable pageable);
    long countByUserIdAndIsActiveTrue(UUID userId);
}
