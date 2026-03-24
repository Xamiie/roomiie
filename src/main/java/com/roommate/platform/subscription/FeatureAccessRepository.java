package com.roommate.platform.subscription;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface FeatureAccessRepository extends JpaRepository<FeatureAccess, UUID> {
    boolean existsByPlanNameAndFeatureKeyAndIsAllowedTrue(String planName, String featureKey);
}
