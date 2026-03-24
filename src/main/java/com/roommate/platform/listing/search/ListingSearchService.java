package com.roommate.platform.listing.search;

import com.roommate.platform.listing.Listing;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ListingSearchService {

    private final ListingSearchRepository listingSearchRepository;

    public void syncListing(Listing listing) {
        ListingDocument document = ListingDocument.builder()
                .id(listing.getId())
                .userId(listing.getUserId())
                .title(listing.getTitle())
                .description(listing.getDescription())
                .priceInMinorUnits(listing.getPriceInMinorUnits())
                .country(listing.getCountry())
                .city(listing.getCity())
                .isActive(listing.isActive())
                .build();
        listingSearchRepository.save(document);
        log.debug("Synced listing to Elasticsearch: {}", listing.getId());
    }

    public void removeListing(UUID listingId) {
        listingSearchRepository.deleteById(listingId);
    }

    public Page<ListingDocument> searchListings(String country, String city, Pageable pageable) {
        if (city != null && !city.isBlank()) {
            return listingSearchRepository.findByCountryAndCityAndIsActiveTrue(country, city, pageable);
        }
        return listingSearchRepository.findByCountryAndIsActiveTrue(country, pageable);
    }
}
