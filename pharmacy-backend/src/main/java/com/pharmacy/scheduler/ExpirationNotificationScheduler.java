package com.pharmacy.scheduler;

import com.pharmacy.entity.Drug;
import com.pharmacy.entity.Notification;
import com.pharmacy.repository.DrugRepository;
import com.pharmacy.repository.NotificationRepository;
import com.pharmacy.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * Scheduler for expiration notifications
 * Checks for drugs expiring soon and sends notifications
 * UC9: Уведомления об истечении срока годности
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ExpirationNotificationScheduler {

    private final DrugRepository drugRepository;
    private final NotificationRepository notificationRepository;
    private final EmailService emailService;

    /**
     * Check for expiring drugs daily at 8:00 AM
     * Sends notifications for drugs expiring in 7 days or less
     */
    @Scheduled(cron = "0 0 8 * * *")
    public void checkExpiringDrugs() {
        log.info("=== Starting Expiration Notification Scheduler ===");
        
        try {
            LocalDate today = LocalDate.now();
            LocalDate expiringIn7Days = today.plusDays(7);
            
            // Find drugs expiring within 7 days
            List<Drug> expiringDrugs = drugRepository.findAll().stream()
                    .filter(drug -> drug.getExpiryDate() != null)
                    .filter(drug -> {
                        LocalDate expiryDate = drug.getExpiryDate();
                        return !expiryDate.isBefore(today) && !expiryDate.isAfter(expiringIn7Days);
                    })
                    .toList();
            
            if (!expiringDrugs.isEmpty()) {
                log.info("Found {} drugs expiring within 7 days", expiringDrugs.size());
                
                for (Drug drug : expiringDrugs) {
                    createExpirationNotification(drug);
                }
            } else {
                log.info("No drugs expiring within 7 days");
            }
            
            log.info("=== Expiration Notification Scheduler completed ===");
            
        } catch (Exception e) {
            log.error("Error in expiration notification scheduler", e);
        }
    }

    /**
     * Check for already expired drugs every 6 hours
     * Sends critical alerts for expired products
     */
    @Scheduled(cron = "0 0 */6 * * *")
    public void checkExpiredDrugs() {
        log.info("=== Checking for expired drugs ===");
        
        try {
            LocalDate today = LocalDate.now();
            
            // Find already expired drugs
            List<Drug> expiredDrugs = drugRepository.findAll().stream()
                    .filter(drug -> drug.getExpiryDate() != null)
                    .filter(drug -> drug.getExpiryDate().isBefore(today))
                    .toList();
            
            if (!expiredDrugs.isEmpty()) {
                log.warn("Found {} expired drugs", expiredDrugs.size());
                
                for (Drug drug : expiredDrugs) {
                    createCriticalExpirationNotification(drug);
                }
            }
            
        } catch (Exception e) {
            log.error("Error checking expired drugs", e);
        }
    }

    /**
     * Create notification for drug expiring soon (within 7 days)
     */
    private void createExpirationNotification(Drug drug) {
        try {
            String message = String.format("Drug '%s' will expire on %s. Only %d days left.",
                    drug.getName(),
                    drug.getExpiryDate(),
                    java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), drug.getExpiryDate()));
            
            Notification notification = Notification.builder()
                    .messageType("EXPIRATION_WARNING")
                    .content(message)
                    .severity("WARNING")
                    .build();
            
            notificationRepository.save(notification);
            
            // Send email to admins
            emailService.sendAdminNotification(
                    "Drug Expiration Warning",
                    message
            );
            
            log.info("Created expiration notification for drug: {}", drug.getName());
            
        } catch (Exception e) {
            log.error("Error creating expiration notification for drug: {}", drug.getName(), e);
        }
    }

    /**
     * Create critical notification for already expired drug
     */
    private void createCriticalExpirationNotification(Drug drug) {
        try {
            String message = String.format("CRITICAL ALERT: Drug '%s' expired on %s. " +
                    "Must be removed from inventory immediately.",
                    drug.getName(),
                    drug.getExpiryDate());
            
            Notification notification = Notification.builder()
                    .messageType("EXPIRATION_CRITICAL")
                    .content(message)
                    .severity("CRITICAL")
                    .build();
            
            notificationRepository.save(notification);
            
            // Send urgent email to admins
            emailService.sendUrgentAdminNotification(
                    "CRITICAL: Drug Expired - Immediate Action Required",
                    message
            );
            
            log.warn("Created CRITICAL expiration notification for drug: {}", drug.getName());
            
        } catch (Exception e) {
            log.error("Error creating critical expiration notification for drug: {}", drug.getName(), e);
        }
    }
}
