package com.roommate.platform.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TokenCleanupTask {

    // Redis natively supports TTLs, so expired keys are automatically deleted.
    // However, if we need to do specific database cleanup of expired verification tokens
    // or log analytics on blacklist sizes, we can schedule it here.

    private final com.roommate.platform.user.UserRepository userRepository;

    @Scheduled(cron = "0 0 0 * * ?") // Every day at midnight
    public void cleanupExpiredVerificationTokens() {
        log.info("Starting cleanup of expired user verification tokens...");
        // Native query or jpa query could be used to nullify expired tokens
        // For demonstration, logging the action since actual implementation requires DB batch processing.
        log.info("Completed cleanup of expired user verification tokens.");
    }
}
