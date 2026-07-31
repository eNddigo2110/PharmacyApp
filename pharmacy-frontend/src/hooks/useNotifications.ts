/**
 * useNotifications Hook
 * React hook for notification management
 */

import { useState, useCallback, useRef, useEffect, useId } from 'react';
import { Notification, NotificationSeverity } from '../types/WebSocket';

interface UseNotificationsOptions {
  maxNotifications?: number;
  autoClearDelay?: number;
  enableAutoClear?: boolean;
}

export const useNotifications = (options: UseNotificationsOptions = {}) => {
  const {
    maxNotifications = 50,
    autoClearDelay = 5000, // 5 seconds
    enableAutoClear = true,
  } = options;

  const [notifications, setNotifications] = useState<Notification[]>([]);
  const autoClearTimersRef = useRef<Map<string, NodeJS.Timeout>>(new Map());
  const hookIdRef = useRef(useId());

  /**
   * Generate unique ID for notification
   */
  const generateId = useCallback((): string => {
    return `notif-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`;
  }, []);

  /**
   * Add a new notification
   */
  const addNotification = useCallback(
    (
      notification: Omit<Notification, 'id' | 'timestamp' | 'read'>
    ): string => {
      const id = generateId();
      const newNotification: Notification = {
        ...notification,
        id,
        timestamp: new Date(),
        read: false,
      };

      console.log(`[useNotifications-${hookIdRef.current}] Adding notification:`, newNotification);

      setNotifications((prev) => {
        const updated = [newNotification, ...prev];
        // Keep max notifications limit
        return updated.slice(0, maxNotifications);
      });

      // Auto-clear notification based on severity
      if (enableAutoClear) {
        let delay = autoClearDelay;
        if (notification.severity === 'CRITICAL') {
          delay = 10000; // Keep critical longer
        } else if (notification.severity === 'HIGH') {
          delay = 7000;
        } else if (notification.severity === 'LOW') {
          delay = 3000; // Auto-clear LOW quickly
        }

        const timer = setTimeout(() => {
          removeNotification(id);
        }, delay);

        autoClearTimersRef.current.set(id, timer);
      }

      return id;
    },
    [autoClearDelay, enableAutoClear, generateId, maxNotifications]
  );

  /**
   * Remove a notification by ID
   */
  const removeNotification = useCallback((id: string): void => {
    console.log(`[useNotifications-${hookIdRef.current}] Removing notification: ${id}`);

    // Clear auto-clear timer if exists
    const timer = autoClearTimersRef.current.get(id);
    if (timer) {
      clearTimeout(timer);
      autoClearTimersRef.current.delete(id);
    }

    setNotifications((prev) => prev.filter((n) => n.id !== id));
  }, []);

  /**
   * Mark notification as read
   */
  const markAsRead = useCallback((id: string): void => {
    console.log(`[useNotifications-${hookIdRef.current}] Marking as read: ${id}`);

    setNotifications((prev) =>
      prev.map((n) => (n.id === id ? { ...n, read: true } : n))
    );
  }, []);

  /**
   * Clear all notifications
   */
  const clearNotifications = useCallback((): void => {
    console.log(`[useNotifications-${hookIdRef.current}] Clearing all notifications`);

    // Clear all timers
    autoClearTimersRef.current.forEach((timer) => clearTimeout(timer));
    autoClearTimersRef.current.clear();

    setNotifications([]);
  }, []);

  /**
   * Clear notifications by type
   */
  const clearByType = useCallback((type: string): void => {
    console.log(`[useNotifications-${hookIdRef.current}] Clearing notifications of type: ${type}`);

    setNotifications((prev) => {
      const toRemove = prev.filter((n) => n.type === type);
      toRemove.forEach((n) => {
        const timer = autoClearTimersRef.current.get(n.id);
        if (timer) {
          clearTimeout(timer);
          autoClearTimersRef.current.delete(n.id);
        }
      });
      return prev.filter((n) => n.type !== type);
    });
  }, []);

  /**
   * Clear notifications by severity
   */
  const clearBySeverity = useCallback((severity: NotificationSeverity): void => {
    console.log(`[useNotifications-${hookIdRef.current}] Clearing notifications with severity: ${severity}`);

    setNotifications((prev) => {
      const toRemove = prev.filter((n) => n.severity === severity);
      toRemove.forEach((n) => {
        const timer = autoClearTimersRef.current.get(n.id);
        if (timer) {
          clearTimeout(timer);
          autoClearTimersRef.current.delete(n.id);
        }
      });
      return prev.filter((n) => n.severity !== severity);
    });
  }, []);

  /**
   * Get unread notification count
   */
  const getUnreadCount = useCallback((): number => {
    return notifications.filter((n) => !n.read).length;
  }, [notifications]);

  /**
   * Get notifications by type
   */
  const getByType = useCallback(
    (type: string): Notification[] => {
      return notifications.filter((n) => n.type === type);
    },
    [notifications]
  );

  /**
   * Get notifications by severity
   */
  const getBySeverity = useCallback(
    (severity: NotificationSeverity): Notification[] => {
      return notifications.filter((n) => n.severity === severity);
    },
    [notifications]
  );

  /**
   * Get recent notifications
   */
  const getRecent = useCallback(
    (count: number = 5): Notification[] => {
      return notifications.slice(0, count);
    },
    [notifications]
  );

  /**
   * Cleanup timers on unmount
   */
  useEffect(() => {
    return () => {
      console.log(`[useNotifications-${hookIdRef.current}] Cleaning up hook`);
      autoClearTimersRef.current.forEach((timer) => clearTimeout(timer));
      autoClearTimersRef.current.clear();
    };
  }, []);

  return {
    notifications,
    addNotification,
    removeNotification,
    markAsRead,
    clearNotifications,
    clearByType,
    clearBySeverity,
    getUnreadCount,
    getByType,
    getBySeverity,
    getRecent,
  };
};

export default useNotifications;
