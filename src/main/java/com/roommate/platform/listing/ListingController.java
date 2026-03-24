package com.roommate.platform.listing;

import com.roommate.platform.listing.dto.CreateListingRequest;
import com.roommate.platform.listing.dto.ListingResponse;
import com.roommate.platform.user.CustomUserDetailsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/listings")
@RequiredArgsConstructor
public class ListingController {

    private final ListingService listingService;

    @PostMapping
    public ResponseEntity<ListingResponse> createListing(
            @AuthenticationPrincipal CustomUserDetailsService.CustomUserDetails userDetails,
            @RequestBody @Valid CreateListingRequest request) {
        ListingResponse response = listingService.createListing(userDetails.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    private final com.roommate.platform.listing.search.ListingSearchService listingSearchService;

    @GetMapping
    public ResponseEntity<Page<ListingResponse>> getLocalListings(
            @AuthenticationPrincipal CustomUserDetailsService.CustomUserDetails userDetails,
            Pageable pageable) {
        return ResponseEntity.ok(listingService.getListingsInMyCountry(userDetails.getId(), pageable));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<com.roommate.platform.listing.search.ListingDocument>> searchListings(
            @AuthenticationPrincipal CustomUserDetailsService.CustomUserDetails userDetails,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String city,
            Pageable pageable) {
        return ResponseEntity.ok(listingSearchService.searchListings(userDetails.getCountry(), city, pageable));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateListing(
            @AuthenticationPrincipal CustomUserDetailsService.CustomUserDetails userDetails,
            @PathVariable UUID id) {
        listingService.deactivateListing(userDetails.getId(), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/image")
    public ResponseEntity<ListingResponse> uploadImage(
            @AuthenticationPrincipal CustomUserDetailsService.CustomUserDetails userDetails,
            @PathVariable UUID id,
            @org.springframework.web.bind.annotation.RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        ListingResponse response = listingService.uploadListingImage(userDetails.getId(), id, file);
        return ResponseEntity.ok(response);
    }
}
