package com.roommate.platform.listing.search;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.UUID;

public interface ListingSearchRepository extends ElasticsearchRepository<ListingDocument, UUID> {
    Page<ListingDocument> findByCountryAndIsActiveTrue(String country, Pageable pageable);
    Page<ListingDocument> findByCountryAndCityAndIsActiveTrue(String country, String city, Pageable pageable);
}
