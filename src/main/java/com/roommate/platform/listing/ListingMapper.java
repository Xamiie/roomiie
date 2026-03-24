package com.roommate.platform.listing;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import com.roommate.platform.listing.dto.ListingResponse;
import com.roommate.platform.listing.dto.CreateListingRequest;

@Mapper(componentModel = "spring")
public interface ListingMapper {
    ListingMapper INSTANCE = Mappers.getMapper(ListingMapper.class);

    ListingResponse toResponse(Listing listing);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "country", ignore = true)
    @Mapping(target = "currency", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "imageUrl", ignore = true)
    Listing toEntity(CreateListingRequest request);
}
