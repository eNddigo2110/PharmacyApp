package com.pharmacy.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Entity for tracking email audit trail.
 * Stores all email send attempts for audit, retry, and troubleshooting purposes.
 */
@Entity
@Table(name = "email_audit", indexes = {
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_recipient", columnList = "recipient_email"),
    @Index(name = "idx_sent_at", columnList = "sent_at"),
    @Index(name = "idx_message_type", columnList = "message_type")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmailAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String recipientEmail;

    @Column(nullable = false)
    private String subject;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EmailMessageType messageType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EmailStatus status;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @Column(name = "attempt_count")
    @Builder.Default
    private Integer attemptCount = 0;

    @Column(name = "last_error", columnDefinition = "TEXT")
    private String lastError;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(columnDefinition = "TEXT")
    private String templateName;

    @Column(columnDefinition = "TEXT")
    private String templateVars;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = EmailStatus.QUEUED;
        }
        if (attemptCount == null) {
            attemptCount = 0;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Email message types
     */
    public enum EmailMessageType {
        ORDER_CONFIRMATION,
        LOW_STOCK_ALERT,
        OUT_OF_STOCK_ALERT,
        EXPIRY_WARNING,
        REGISTRATION_CONFIRMATION,
        PASSWORD_RESET,
        APPROVAL_NOTIFICATION,
        AUTO_REORDER_NOTIFICATION,
        WELCOME_EMAIL,
        GENERAL_NOTIFICATION
    }

    /**
     * Email delivery status
     */
    public enum EmailStatus {
        QUEUED,
        SENDING,
        SENT,
        FAILED,
        BOUNCED,
        UNSUBSCRIBED
    }
}
