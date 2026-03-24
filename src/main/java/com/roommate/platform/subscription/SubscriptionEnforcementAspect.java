package com.roommate.platform.subscription;

import com.roommate.platform.common.error.SubscriptionException;
import com.roommate.platform.user.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

@Aspect
@Component
@RequiredArgsConstructor
public class SubscriptionEnforcementAspect {

    private final SubscriptionRepository subscriptionRepository;

    private final FeatureAccessRepository featureAccessRepository;

    @Before("@annotation(requiresFeature)")
    public void enforceFeatureAccess(JoinPoint joinPoint, RequiresFeature requiresFeature) {
        String requiredFeature = requiresFeature.value();
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
            || !(authentication.getPrincipal() instanceof CustomUserDetailsService.CustomUserDetails userDetails)) {
            throw new SubscriptionException("SUB_002", "Authentication required to access this feature");
        }

        Subscription subscription = subscriptionRepository.findByUserId(userDetails.getId())
                .orElse(Subscription.builder()
                        .userId(userDetails.getId())
                        .planType(PlanType.FREE)
                        .isActive(true)
                        .build());

        // Check if subscription expired
        if (subscription.getPlanType() != PlanType.FREE) {
             if (subscription.getCurrentPeriodEnd() != null && subscription.getCurrentPeriodEnd().isBefore(OffsetDateTime.now())) {
                 subscription.setPlanType(PlanType.FREE); // Downgrade to FREE
                 subscriptionRepository.save(subscription);
             }
        }

        boolean hasFeatureEnum = subscription.getPlanType().hasFeature(requiredFeature);
        // Fallback or override via DB if present
        boolean hasFeatureDb = featureAccessRepository.existsByPlanNameAndFeatureKeyAndIsAllowedTrue(
                subscription.getPlanType().name(), requiredFeature);

        if (!hasFeatureEnum && !hasFeatureDb) {
            throw new SubscriptionException("SUB_001", "Upgrade your plan to access feature: " + requiredFeature);
        }
    }
}
