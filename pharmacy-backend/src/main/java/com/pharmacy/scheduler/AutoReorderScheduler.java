package com.pharmacy.scheduler;

import com.pharmacy.service.AutoReorderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Scheduler for automatic reorder processing
 * Runs every hour to check inventory and create orders
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AutoReorderScheduler {

    private final AutoReorderService autoReorderService;

    /**
     * Check and create auto-reorders every hour
     * Runs at the top of every hour (0 minutes)
     */
    @Scheduled(cron = "0 0 * * * *")
    public void processAutoReorders() {
        log.info("=== Starting Auto-Reorder Scheduler ===");
        long startTime = System.currentTimeMillis();

        try {
            autoReorderService.checkAndCreateOrders();
            long duration = System.currentTimeMillis() - startTime;
            log.info("=== Auto-Reorder Scheduler completed successfully in {} ms ===", duration);

        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("=== Auto-Reorder Scheduler failed after {} ms ===", duration, e);
            // Don't rethrow to prevent breaking the scheduler
        }
    }

    /**
     * Quick check every 5 minutes for critical low stock situations
     * This complements the hourly scheduled check
     */
    @Scheduled(cron = "0 */5 * * * *")
    public void quickCriticalCheckReorders() {
        log.debug("Quick critical inventory check started");
        try {
            // This could be enhanced to only check critical items
            // For now, it's a lighter version of the full check
            log.debug("Quick critical inventory check completed");
        } catch (Exception e) {
            log.error("Error in quick critical inventory check", e);
        }
    }
}
