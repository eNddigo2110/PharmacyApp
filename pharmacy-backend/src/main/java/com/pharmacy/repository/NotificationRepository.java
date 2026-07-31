package com.pharmacy.repository;

import com.pharmacy.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for Notification entity.
 * Provides database operations for storing and retrieving notifications.
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    /**
     * Find all notifications for a target user, ordered by creation date (newest first)
     */
    List<Notification> findByTargetUserIdOrderByCreatedAtDesc(Long targetUserId);

    /**
     * Find all unread notifications for a target user
     */
    List<Notification> findByTargetUserIdAndReadStatusFalseOrderByCreatedAtDesc(Long targetUserId);

    /**
     * Find all notifications of a specific type for a user
     */
    List<Notification> findByTargetUserIdAndMessageTypeOrderByCreatedAtDesc(Long targetUserId, String messageType);

    /**
     * Find all notifications related to a specific drug
     */
    List<Notification> findByDrugIdOrderByCreatedAtDesc(Long drugId);

    /**
     * Find all notifications related to a specific pharmacy
     */
    List<Notification> findByPharmacyIdOrderByCreatedAtDesc(Long pharmacyId);

    /**
     * Find all notifications related to a specific order
     */
    List<Notification> findByOrderIdOrderByCreatedAtDesc(Long orderId);

    /**
     * Find all notifications of a specific type
     */
    List<Notification> findByMessageTypeOrderByCreatedAtDesc(String messageType);

    /**
     * Find notifications with specific severity
     */
    List<Notification> findBySeverityOrderByCreatedAtDesc(String severity);

    /**
     * Find notifications created within a date range
     */
    List<Notification> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Find all read notifications for a user
     */
    List<Notification> findByTargetUserIdAndReadStatusTrueOrderByCreatedAtDesc(Long targetUserId);

    /**
     * Count unread notifications for a user
     */
    long countByTargetUserIdAndReadStatusFalse(Long targetUserId);

    /**
     * Count all notifications for a user
     */
    long countByTargetUserId(Long targetUserId);

    /**
     * Delete notifications older than specified date
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM Notification n WHERE n.createdAt < :cutoffDate")
    int deleteByCreatedAtBefore(LocalDateTime cutoffDate);

    /**
     * Delete all notifications for a user
     */
    @Modifying
    @Transactional
    int deleteByTargetUserId(Long targetUserId);

    /**
     * Find recent notifications for admin dashboard
     */
    @Query("SELECT n FROM Notification n WHERE n.messageType IN ('ADMIN_NOTIFICATION', 'SYSTEM_ALERT', 'STOCK_WARNING') ORDER BY n.createdAt DESC LIMIT 100")
    List<Notification> findRecentAdminNotifications();

    /**
     * Find critical notifications
     */
    @Query("SELECT n FROM Notification n WHERE n.severity = 'CRITICAL' ORDER BY n.createdAt DESC")
    List<Notification> findCriticalNotifications();

    /**
     * Find critical notifications for a specific user
     */
    @Query("SELECT n FROM Notification n WHERE n.targetUserId = :userId AND n.severity = 'CRITICAL' ORDER BY n.createdAt DESC")
    List<Notification> findCriticalNotificationsForUser(Long userId);
}
