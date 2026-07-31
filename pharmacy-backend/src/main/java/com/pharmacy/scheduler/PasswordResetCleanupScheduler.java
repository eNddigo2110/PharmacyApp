package com.pharmacy.scheduler;

import com.pharmacy.service.PasswordResetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PasswordResetCleanupScheduler {

    private final PasswordResetService passwordResetService;

    /**
     * Run daily cleanup of expired password reset tokens
     * Runs every day at 2 AM (02:00:00)
     */
    @Scheduled(cron = "0 0 2 * * *")
    public void cleanupExpiredTokens() {
        log.info("Starting scheduled cleanup of expired password reset tokens");
        try {
            passwordResetService.cleanupExpiredTokens();
        } catch (Exception e) {
            log.error("Error in scheduled password reset cleanup", e);
        }
    }
}
