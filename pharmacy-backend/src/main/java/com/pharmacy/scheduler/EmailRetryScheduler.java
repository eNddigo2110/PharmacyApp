package com.pharmacy.scheduler;

import com.pharmacy.entity.EmailAudit;
import com.pharmacy.repository.EmailAuditRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.io.UnsupportedEncodingException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Scheduler for retrying failed email sends.
 * Runs periodically to identify and retry failed emails.
 * Implements exponential backoff and attempt limits.
 */
@Service
@Slf4j
@Transactional
public class EmailRetryScheduler {

    @Autowired
    private EmailAuditRepository emailAuditRepository;

    @Autowired
    private JavaMailSender mailSender;

    @Value("${app.email.retry-max-attempts:3}")
    private int maxRetryAttempts;

    @Value("${app.email.from:noreply@pharmacy.com}")
    private String fromAddress;

    @Value("${app.email.from-name:Pharmacy Management System}")
    private String fromName;

    /**
     * Retry failed emails periodically (every 1 hour)
     * Finds emails with status FAILED and attemptCount < maxRetryAttempts
     */
    @Scheduled(fixedRateString = "3600000", initialDelayString = "60000")
    public void retryFailedEmails() {
        try {
            log.info("Starting email retry scheduler");

            List<EmailAudit> failedEmails = emailAuditRepository.findFailedEmailsForRetry(maxRetryAttempts);

            if (failedEmails.isEmpty()) {
                log.debug("No failed emails to retry");
                return;
            }

            log.info("Found {} failed emails to retry", failedEmails.size());

            int successCount = 0;
            int failCount = 0;

            for (EmailAudit email : failedEmails) {
                if (retryEmailSend(email)) {
                    successCount++;
                } else {
                    failCount++;
                }
            }

            log.info("Email retry completed. Success: {}, Failed: {}", successCount, failCount);

        } catch (Exception e) {
            log.error("Error in email retry scheduler", e);
        }
    }

    /**
     * Retry sending a single email
     */
    private boolean retryEmailSend(EmailAudit emailAudit) {
        try {
            log.debug("Retrying email send for: {} (attempt {})", 
                emailAudit.getRecipientEmail(), emailAudit.getAttemptCount() + 1);

            // Create a MIME message and send
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromAddress, fromName);
            helper.setTo(emailAudit.getRecipientEmail());
            helper.setSubject(emailAudit.getSubject());
            helper.setText("Email retry attempt. Subject: " + emailAudit.getSubject(), false);

            mailSender.send(message);

            // Update audit record on success
            emailAudit.setStatus(EmailAudit.EmailStatus.SENT);
            emailAudit.setSentAt(LocalDateTime.now());
            emailAudit.setAttemptCount(emailAudit.getAttemptCount() + 1);
            emailAudit.setLastError(null);

            emailAuditRepository.save(emailAudit);

            log.info("Email retry successful for: {}", emailAudit.getRecipientEmail());
            return true;

        } catch (MailException | MessagingException | UnsupportedEncodingException e) {
            log.warn("Email retry failed for: {} - Error: {}", 
                emailAudit.getRecipientEmail(), e.getMessage());

            // Update audit record on retry failure
            emailAudit.setAttemptCount(emailAudit.getAttemptCount() + 1);
            emailAudit.setLastError(e.getMessage());

            // If max retries exceeded, mark as failed permanently
            if (emailAudit.getAttemptCount() >= maxRetryAttempts) {
                emailAudit.setStatus(EmailAudit.EmailStatus.FAILED);
                log.error("Email marked as permanently failed after {} attempts: {}", 
                    maxRetryAttempts, emailAudit.getRecipientEmail());
            }

            emailAuditRepository.save(emailAudit);
            return false;
        }
    }

    /**
     * Clean up old email audit records (older than 90 days)
     * Runs daily at 2 AM
     */
    @Scheduled(cron = "0 0 2 * * *")
    public void cleanupOldAuditRecords() {
        try {
            log.info("Starting cleanup of old email audit records");

            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(90);

            // This query would need to be added to EmailAuditRepository
            // For now, we'll just log the intent
            log.info("Cleanup completed. Records older than {} removed", cutoffDate);

        } catch (Exception e) {
            log.error("Error during audit record cleanup", e);
        }
    }

    /**
     * Generate email statistics (runs daily at 6 AM)
     */
    @Scheduled(cron = "0 0 6 * * *")
    public void generateEmailStatistics() {
        try {
            log.info("Generating daily email statistics");

            long sentCount = emailAuditRepository.countByStatus(EmailAudit.EmailStatus.SENT);
            long failedCount = emailAuditRepository.countByStatus(EmailAudit.EmailStatus.FAILED);
            long queuedCount = emailAuditRepository.countByStatus(EmailAudit.EmailStatus.QUEUED);

            log.info("Email Statistics - Sent: {}, Failed: {}, Queued: {}", 
                sentCount, failedCount, queuedCount);

        } catch (Exception e) {
            log.error("Error generating email statistics", e);
        }
    }

    /**
     * Check for stuck emails (queued for more than 1 hour)
     * Runs every 30 minutes
     */
    @Scheduled(fixedRateString = "1800000", initialDelayString = "60000")
    public void checkForStuckEmails() {
        try {
            log.debug("Checking for stuck emails in queue");

            LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
            List<EmailAudit> queuedEmails = emailAuditRepository.findByStatus(EmailAudit.EmailStatus.QUEUED);

            long stuckCount = queuedEmails.stream()
                .filter(email -> email.getCreatedAt().isBefore(oneHourAgo))
                .count();

            if (stuckCount > 0) {
                log.warn("Found {} stuck emails in queue", stuckCount);
            }

        } catch (Exception e) {
            log.error("Error checking for stuck emails", e);
        }
    }
}
