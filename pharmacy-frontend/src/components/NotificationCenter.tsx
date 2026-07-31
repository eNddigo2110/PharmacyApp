/**
 * NotificationCenter Component
 * Displays all real-time notifications in a list
 */

import React, { useState } from 'react';
import { X, Trash2, AlertCircle, AlertTriangle, Info, CheckCircle } from 'lucide-react';
import { Notification, NotificationSeverity } from '../types/WebSocket';

interface NotificationCenterProps {
  notifications: Notification[];
  onRemove: (id: string) => void;
  onMarkAsRead: (id: string) => void;
  onClear: () => void;
  isOpen?: boolean;
  onClose?: () => void;
}

/**
 * Get color scheme based on severity
 */
const getSeverityColor = (severity: NotificationSeverity) => {
  switch (severity) {
    case 'CRITICAL':
      return {
        bg: 'bg-red-50',
        border: 'border-red-200',
        icon: 'text-red-600',
        badge: 'bg-red-500',
        text: 'text-red-800',
      };
    case 'HIGH':
      return {
        bg: 'bg-orange-50',
        border: 'border-orange-200',
        icon: 'text-orange-600',
        badge: 'bg-orange-500',
        text: 'text-orange-800',
      };
    case 'NORMAL':
      return {
        bg: 'bg-green-50',
        border: 'border-green-200',
        icon: 'text-green-600',
        badge: 'bg-green-500',
        text: 'text-green-800',
      };
    case 'LOW':
      return {
        bg: 'bg-blue-50',
        border: 'border-blue-200',
        icon: 'text-blue-600',
        badge: 'bg-blue-500',
        text: 'text-blue-800',
      };
    default:
      return {
        bg: 'bg-gray-50',
        border: 'border-gray-200',
        icon: 'text-gray-600',
        badge: 'bg-gray-500',
        text: 'text-gray-800',
      };
  }
};

/**
 * Get icon based on severity
 */
const getSeverityIcon = (severity: NotificationSeverity, className: string) => {
  switch (severity) {
    case 'CRITICAL':
      return <AlertCircle className={className} />;
    case 'HIGH':
      return <AlertTriangle className={className} />;
    case 'NORMAL':
      return <CheckCircle className={className} />;
    case 'LOW':
      return <Info className={className} />;
    default:
      return <Info className={className} />;
  }
};

/**
 * Single notification item
 */
const NotificationItem: React.FC<{
  notification: Notification;
  onRemove: () => void;
  onMarkAsRead: () => void;
}> = ({ notification, onRemove, onMarkAsRead }) => {
  const colors = getSeverityColor(notification.severity);

  return (
    <div
      className={`${colors.bg} ${colors.border} border rounded-lg p-4 mb-3 transition-all hover:shadow-md cursor-pointer`}
      onClick={onMarkAsRead}
    >
      <div className="flex items-start gap-3">
        {/* Icon */}
        <div className="flex-shrink-0 pt-0.5">
          {getSeverityIcon(notification.severity, `${colors.icon} w-5 h-5`)}
        </div>

        {/* Content */}
        <div className="flex-1 min-w-0">
          <div className="flex items-start justify-between gap-2">
            <div className="flex-1">
              <h3 className={`font-semibold text-sm ${colors.text}`}>
                {notification.title}
              </h3>
              <p className={`text-sm mt-0.5 ${colors.text} opacity-90`}>
                {notification.message}
              </p>
            </div>

            {/* Unread indicator */}
            {!notification.read && (
              <div className={`flex-shrink-0 ${colors.badge} w-2 h-2 rounded-full`} />
            )}
          </div>

          {/* Extra data if available */}
          {notification.data && Object.keys(notification.data).length > 0 && (
            <div className="mt-2 text-xs opacity-75 bg-white bg-opacity-50 p-2 rounded">
              {Object.entries(notification.data)
                .slice(0, 2)
                .map(([key, value]) => (
                  <div key={key}>
                    <strong>{key}:</strong> {JSON.stringify(value)}
                  </div>
                ))}
            </div>
          )}

          {/* Footer */}
          <div className="flex items-center justify-between mt-2 text-xs opacity-60">
            <span>{notification.timestamp.toLocaleTimeString()}</span>
          </div>
        </div>

        {/* Remove button */}
        <button
          onClick={(e) => {
            e.stopPropagation();
            onRemove();
          }}
          className={`flex-shrink-0 ${colors.icon} hover:opacity-70 transition-opacity`}
          title="Remove notification"
          aria-label="Remove notification"
        >
          <X className="w-5 h-5" />
        </button>
      </div>
    </div>
  );
};

/**
 * NotificationCenter Component
 */
export const NotificationCenter: React.FC<NotificationCenterProps> = ({
  notifications,
  onRemove,
  onMarkAsRead,
  onClear,
  isOpen = true,
  onClose,
}) => {
  const [filter, setFilter] = useState<NotificationSeverity | 'ALL'>('ALL');

  const filteredNotifications =
    filter === 'ALL'
      ? notifications
      : notifications.filter((n) => n.severity === filter);

  const unreadCount = notifications.filter((n) => !n.read).length;

  if (!isOpen) {
    return null;
  }

  return (
    <div className="fixed inset-0 bg-black bg-opacity-50 z-40 flex items-center justify-center p-4">
      <div className="bg-white rounded-lg shadow-xl max-w-md w-full max-h-[80vh] flex flex-col">
        {/* Header */}
        <div className="flex items-center justify-between p-4 border-b">
          <div className="flex items-center gap-2">
            <h2 className="text-lg font-semibold">Notifications</h2>
            {unreadCount > 0 && (
              <span className="bg-red-500 text-white text-xs font-bold px-2 py-1 rounded-full">
                {unreadCount}
              </span>
            )}
          </div>
          <button
            onClick={onClose}
            className="text-gray-500 hover:text-gray-700 transition-colors"
            aria-label="Close notifications"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Filter buttons */}
        <div className="flex gap-1 p-3 border-b bg-gray-50 overflow-x-auto">
          {(['ALL', 'CRITICAL', 'HIGH', 'NORMAL', 'LOW'] as const).map((severity) => (
            <button
              key={severity}
              onClick={() => setFilter(severity)}
              className={`px-3 py-1 rounded-full text-xs font-medium whitespace-nowrap transition-colors ${
                filter === severity
                  ? 'bg-blue-500 text-white'
                  : 'bg-white border border-gray-200 text-gray-700 hover:border-blue-500'
              }`}
            >
              {severity}
            </button>
          ))}
        </div>

        {/* Notifications list */}
        <div className="flex-1 overflow-y-auto p-4">
          {filteredNotifications.length === 0 ? (
            <div className="flex items-center justify-center h-full text-gray-500">
              <p>No notifications</p>
            </div>
          ) : (
            <div>
              {filteredNotifications.map((notification) => (
                <NotificationItem
                  key={notification.id}
                  notification={notification}
                  onRemove={() => onRemove(notification.id)}
                  onMarkAsRead={() => onMarkAsRead(notification.id)}
                />
              ))}
            </div>
          )}
        </div>

        {/* Footer */}
        {notifications.length > 0 && (
          <div className="flex gap-2 p-4 border-t bg-gray-50">
            <button
              onClick={onClear}
              className="flex-1 flex items-center justify-center gap-2 px-3 py-2 rounded-lg border border-red-200 text-red-600 hover:bg-red-50 transition-colors font-medium text-sm"
            >
              <Trash2 className="w-4 h-4" />
              Clear All
            </button>
          </div>
        )}
      </div>
    </div>
  );
};

export default NotificationCenter;
