package com.pharmacy.entity;

import lombok.*;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity for storing notification history in the database.
 * Tracks all notifications sent to users for audit and retrieval purposes.
 */
@Entity
@Table(name = "notifications", indexes = {
    @Index(name = "idx_notification_target_user", columnList = "target_user_id"),
    @Index(name = "idx_notification_created_at", columnList = "created_at"),
    @Index(name = "idx_notification_read_status", columnList = "read_status"),
    @Index(name = "idx_notification_type", columnList = "message_type")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Type of notification message
     */
    @Column(nullable = false)
    private String messageType;

    /**
     * The content/body of the notification
     */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    /**
     * Severity level of the notification
     */
    @Column(nullable = false)
    private String severity;

    /**
     * ID of the user who triggered the notification (source)
     */
    @Column(name = "source_user_id")
    private Long sourceUserId;

    /**
     * ID of the user who should receive this notification (target)
     */
    @Column(name = "target_user_id")
    private Long targetUserId;

    /**
     * Related drug ID (if applicable)
     */
    @Column(name = "drug_id")
    private Long drugId;

    /**
     * Related pharmacy ID (if applicable)
     */
    @Column(name = "pharmacy_id")
    private Long pharmacyId;

    /**
     * Related order ID (if applicable)
     */
    @Column(name = "order_id")
    private Long orderId;

    /**
     * Whether the notification has been read by the recipient
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean readStatus = false;

    /**
     * Timestamp when the notification was created
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Timestamp when the notification was last updated
     */
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Timestamp when the notification was read (if read)
     */
    @Column(name = "read_at")
    private LocalDateTime readAt;

    /**
     * Additional metadata stored as JSON
     */
    @Column(columnDefinition = "TEXT")
    private String metadata;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.readStatus == null) {
            this.readStatus = false;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
