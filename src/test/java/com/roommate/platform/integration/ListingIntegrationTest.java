package com.roommate.platform.integration;

import com.roommate.platform.common.error.GeoException;
import com.roommate.platform.common.error.SubscriptionException;
import com.roommate.platform.listing.ListingService;
import com.roommate.platform.listing.dto.CreateListingRequest;
import com.roommate.platform.listing.dto.ListingResponse;
import com.roommate.platform.subscription.PlanType;
import com.roommate.platform.subscription.Subscription;
import com.roommate.platform.subscription.SubscriptionRepository;
import com.roommate.platform.user.User;
import com.roommate.platform.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ListingIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private ListingService listingService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    private User testUser;

    @BeforeEach
    void setup() {
        userRepository.deleteAll();
        subscriptionRepository.deleteAll();

        testUser = User.builder()
                .email("test" + UUID.randomUUID() + "@example.com")
                .password("password123")
                .firstName("John")
                .lastName("Doe")
                .country("US")
                .currency("USD")
                .isEmailVerified(true)
                .build();
        userRepository.save(testUser);

        Subscription sub = Subscription.builder()
                .userId(testUser.getId())
                .planType(PlanType.FREE)
                .build();
        subscriptionRepository.save(sub);
    }

    @Test
    void shouldCreateListingWithDerivedCurrency() {
        CreateListingRequest request = new CreateListingRequest(
                "Nice Apartment",
                "A very nice apartment",
                150000L, // $1500.00
                "New York"
        );

        ListingResponse response = listingService.createListing(testUser.getId(), request);

        assertThat(response).isNotNull();
        assertThat(response.country()).isEqualTo("US");
        assertThat(response.currency()).isEqualTo("USD"); // Derived from User
        assertThat(response.title()).isEqualTo("Nice Apartment");
    }
}
