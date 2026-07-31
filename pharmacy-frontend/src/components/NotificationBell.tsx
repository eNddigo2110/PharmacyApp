/**
 * NotificationBell Component
 * Displays notification bell icon with badge and dropdown
 */

import React, { useState, useRef, useEffect } from 'react';
import { Bell, X } from 'lucide-react';
import { Notification, NotificationSeverity } from '../types/WebSocket';

interface NotificationBellProps {
  notifications: Notification[];
  unreadCount: number;
  onRemove: (id: string) => void;
  onMarkAsRead: (id: string) => void;
  onOpenCenter: () => void;
  maxRecentCount?: number;
}

/**
 * Get color scheme based on severity
 */
const getSeverityColor = (severity: NotificationSeverity) => {
  switch (severity) {
    case 'CRITICAL':
      return 'text-red-600 bg-red-50 border-red-200';
    case 'HIGH':
      return 'text-orange-600 bg-orange-50 border-orange-200';
    case 'NORMAL':
      return 'text-green-600 bg-green-50 border-green-200';
    case 'LOW':
      return 'text-blue-600 bg-blue-50 border-blue-200';
    default:
      return 'text-gray-600 bg-gray-50 border-gray-200';
  }
};

/**
 * Dropdown notification item
 */
const DropdownNotificationItem: React.FC<{
  notification: Notification;
  onRemove: () => void;
  onMarkAsRead: () => void;
}> = ({ notification, onRemove, onMarkAsRead }) => {
  const colorClass = getSeverityColor(notification.severity);

  return (
    <div
      className={`${colorClass} border rounded p-2 mb-2 text-xs cursor-pointer hover:opacity-80 transition-opacity`}
      onClick={onMarkAsRead}
    >
      <div className="flex items-start justify-between gap-2">
        <div className="flex-1 min-w-0">
          <p className="font-semibold truncate">{notification.title}</p>
          <p className="opacity-80 truncate">{notification.message}</p>
        </div>
        <button
          onClick={(e) => {
            e.stopPropagation();
            onRemove();
          }}
          className="flex-shrink-0 opacity-60 hover:opacity-100 transition-opacity"
        >
          <X className="w-3 h-3" />
        </button>
      </div>
    </div>
  );
};

/**
 * NotificationBell Component
 */
export const NotificationBell: React.FC<NotificationBellProps> = ({
  notifications,
  unreadCount,
  onRemove,
  onMarkAsRead,
  onOpenCenter,
  maxRecentCount = 5,
}) => {
  const [isDropdownOpen, setIsDropdownOpen] = useState(false);
  const dropdownRef = useRef<HTMLDivElement>(null);
  const buttonRef = useRef<HTMLButtonElement>(null);

  const recentNotifications = notifications.slice(0, maxRecentCount);
  const hasNewNotifications = unreadCount > 0;

  // Close dropdown when clicking outside
  useEffect(() => {
    const handleClickOutside = (event: MouseEvent) => {
      if (
        dropdownRef.current &&
        !dropdownRef.current.contains(event.target as Node) &&
        buttonRef.current &&
        !buttonRef.current.contains(event.target as Node)
      ) {
        setIsDropdownOpen(false);
      }
    };

    if (isDropdownOpen) {
      document.addEventListener('mousedown', handleClickOutside);
      return () => {
        document.removeEventListener('mousedown', handleClickOutside);
      };
    }
  }, [isDropdownOpen]);

  return (
    <div className="relative">
      {/* Bell Button */}
      <button
        ref={buttonRef}
        onClick={() => setIsDropdownOpen(!isDropdownOpen)}
        className={`relative p-2 rounded-lg transition-all ${
          hasNewNotifications
            ? 'bg-red-100 text-red-600 hover:bg-red-200'
            : 'text-gray-700 hover:bg-gray-100'
        }`}
        aria-label={`View notifications (${unreadCount} unread)`}
        title={`${unreadCount} unread notifications`}
      >
        {/* Bell Icon */}
        <Bell className="w-5 h-5" />

        {/* Badge with unread count */}
        {unreadCount > 0 && (
          <span
            className={`absolute top-0 right-0 inline-flex items-center justify-center px-2 py-1 text-xs font-bold leading-none transform translate-x-1/2 -translate-y-1/2 ${
              hasNewNotifications ? 'bg-red-600 text-white' : 'bg-gray-600 text-white'
            } rounded-full min-w-max`}
          >
            {unreadCount > 99 ? '99+' : unreadCount}
          </span>
        )}

        {/* Pulsing dot for new notifications */}
        {hasNewNotifications && (
          <div
            className="absolute top-1 right-1 w-2 h-2 bg-red-600 rounded-full animate-pulse"
            aria-hidden="true"
          />
        )}
      </button>

      {/* Dropdown */}
      {isDropdownOpen && (
        <div
          ref={dropdownRef}
          className="absolute right-0 mt-2 w-80 bg-white rounded-lg shadow-xl z-50 border border-gray-200"
        >
          {/* Dropdown Header */}
          <div className="flex items-center justify-between p-3 border-b bg-gray-50 rounded-t-lg">
            <h3 className="font-semibold text-sm">Recent Notifications</h3>
            <button
              onClick={() => setIsDropdownOpen(false)}
              className="text-gray-500 hover:text-gray-700 transition-colors"
              aria-label="Close dropdown"
            >
              <X className="w-4 h-4" />
            </button>
          </div>

          {/* Notifications List */}
          <div className="max-h-96 overflow-y-auto p-3">
            {recentNotifications.length === 0 ? (
              <div className="py-6 text-center text-gray-500 text-sm">
                <p>No notifications yet</p>
              </div>
            ) : (
              <div>
                {recentNotifications.map((notification) => (
                  <DropdownNotificationItem
                    key={notification.id}
                    notification={notification}
                    onRemove={() => onRemove(notification.id)}
                    onMarkAsRead={() => onMarkAsRead(notification.id)}
                  />
                ))}
              </div>
            )}
          </div>

          {/* Dropdown Footer */}
          {notifications.length > 0 && (
            <div className="p-3 border-t bg-gray-50 rounded-b-lg">
              <button
                onClick={() => {
                  setIsDropdownOpen(false);
                  onOpenCenter();
                }}
                className="w-full px-3 py-2 text-sm font-medium text-center text-blue-600 hover:bg-blue-50 rounded-lg transition-colors"
              >
                View All Notifications
              </button>
            </div>
          )}
        </div>
      )}
    </div>
  );
};

export default NotificationBell;
