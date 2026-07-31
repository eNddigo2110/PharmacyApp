package com.pharmacy.repository;

import com.pharmacy.entity.EmailAudit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for email audit records.
 * Handles queries for email tracking, retry logic, and statistics.
 */
@Repository
public interface EmailAuditRepository extends JpaRepository<EmailAudit, Long> {

    /**
     * Find all emails with a specific status
     */
    List<EmailAudit> findByStatus(EmailAudit.EmailStatus status);

    /**
     * Find emails for a specific recipient
     */
    List<EmailAudit> findByRecipientEmail(String recipientEmail);

    /**
     * Find failed emails that should be retried
     * (status = FAILED, attemptCount < maxAttempts)
     */
    @Query("SELECT e FROM EmailAudit e WHERE e.status = 'FAILED' " +
           "AND e.attemptCount < :maxAttempts " +
           "ORDER BY e.updatedAt ASC")
    List<EmailAudit> findFailedEmailsForRetry(@Param("maxAttempts") int maxAttempts);

    /**
     * Find emails by type and date range
     */
    List<EmailAudit> findByMessageTypeAndCreatedAtBetween(
        EmailAudit.EmailMessageType messageType,
        LocalDateTime startDate,
        LocalDateTime endDate
    );

    /**
     * Find emails by recipient and status
     */
    List<EmailAudit> findByRecipientEmailAndStatus(String recipientEmail, EmailAudit.EmailStatus status);

    /**
     * Find paginated emails for a recipient
     */
    Page<EmailAudit> findByRecipientEmailOrderByCreatedAtDesc(String recipientEmail, Pageable pageable);

    /**
     * Check if email was already sent to recipient with same subject
     */
    boolean existsByRecipientEmailAndSubjectAndStatus(String email, String subject, EmailAudit.EmailStatus status);

    /**
     * Get email count by status
     */
    long countByStatus(EmailAudit.EmailStatus status);

    /**
     * Get email count by message type
     */
    long countByMessageType(EmailAudit.EmailMessageType messageType);

    /**
     * Find recently sent emails (sent in last N minutes)
     */
    @Query("SELECT e FROM EmailAudit e WHERE e.status = 'SENT' " +
           "AND e.sentAt > :since ORDER BY e.sentAt DESC")
    List<EmailAudit> findRecentlySentEmails(@Param("since") LocalDateTime since);

    /**
     * Find emails pending for a specific recipient
     */
    List<EmailAudit> findByRecipientEmailAndStatusIn(String recipientEmail, List<EmailAudit.EmailStatus> statuses);
}
