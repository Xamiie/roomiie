package com.roommate.platform.listing;

import com.roommate.platform.common.error.GeoException;
import com.roommate.platform.common.error.ListingException;
import com.roommate.platform.common.error.UserException;
import com.roommate.platform.listing.dto.CreateListingRequest;
import com.roommate.platform.listing.dto.ListingResponse;
import com.roommate.platform.user.User;
import com.roommate.platform.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ListingService {

    private final ListingRepository listingRepository;
    private final UserRepository userRepository;
    private final ListingMapper listingMapper;

    private final com.roommate.platform.listing.search.ListingSearchService listingSearchService;
    private final com.roommate.platform.common.storage.StorageService storageService;

    @Transactional
    public ListingResponse createListing(UUID userId, CreateListingRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserException("USR_002", "User not found"));

        // TODO: Enforce Subscription Limits here. Currently just placeholder logic.
        long activeCount = listingRepository.countByUserIdAndIsActiveTrue(userId);
        if (activeCount >= 1 && "FREE".equals("FREE")) { // Will adapt to real subscription logic
            // throw new SubscriptionException("SUB_001", "Upgrade your plan to create more listings");
        }

        // Enforce Geolocation and Currency rules. Listing MUST take user's country/currency.
        Listing listing = listingMapper.toEntity(request);
        listing.setUserId(user.getId());
        listing.setCountry(user.getCountry());
        listing.setCurrency(user.getCurrency());
        listing.setActive(true);

        Listing savedListing = listingRepository.save(listing);
        listingSearchService.syncListing(savedListing);
        return listingMapper.toResponse(savedListing);
    }

    @Transactional
    public ListingResponse uploadListingImage(UUID userId, UUID listingId, org.springframework.web.multipart.MultipartFile file) {
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ListingException("LST_001", "Listing not found"));

        if (!listing.getUserId().equals(userId)) {
            throw new ListingException("LST_002", "You do not own this listing");
        }

        try {
            String imageUrl = storageService.uploadImage(file, "roommate-platform/listings");
            listing.setImageUrl(imageUrl);
            Listing savedListing = listingRepository.save(listing);
            // If syncing images to ES, do it here
            return listingMapper.toResponse(savedListing);
        } catch (java.io.IOException e) {
            throw new com.roommate.platform.common.error.SystemException("SYS_003", "Image upload failed");
        }
    }

    @Transactional(readOnly = true)
    public Page<ListingResponse> getListingsInMyCountry(UUID userId, Pageable pageable) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserException("USR_002", "User not found"));

        return listingRepository.findByCountryAndIsActiveTrue(user.getCountry(), pageable)
                .map(listingMapper::toResponse);
    }

    @Transactional
    public void deactivateListing(UUID userId, UUID listingId) {
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ListingException("LST_001", "Listing not found"));

        if (!listing.getUserId().equals(userId)) {
            throw new ListingException("LST_002", "You do not own this listing");
        }

        listing.setActive(false);
        listingRepository.save(listing);
        listingSearchService.syncListing(listing);
    }
}
