/**
 * WebSocket Types
 * Defines all TypeScript interfaces for WebSocket messaging
 */

export type ConnectionStatus = 'connecting' | 'connected' | 'disconnected' | 'error' | 'reconnecting';

export type NotificationSeverity = 'CRITICAL' | 'HIGH' | 'NORMAL' | 'LOW';

export interface Notification {
  id: string;
  type: 'inventory-alert' | 'order-status' | 'admin-notification';
  title: string;
  message: string;
  severity: NotificationSeverity;
  timestamp: Date;
  read: boolean;
  data?: Record<string, any>;
}

export interface WebSocketMessage {
  type: 'inventory-alert' | 'order-status' | 'admin-notification';
  title: string;
  message: string;
  severity: NotificationSeverity;
  timestamp: string;
  data?: Record<string, any>;
}

export interface InventoryAlert extends WebSocketMessage {
  type: 'inventory-alert';
  data: {
    productId: number;
    productName: string;
    currentStock: number;
    minimumStock: number;
    warehouseId: number;
  };
}

export interface OrderStatusUpdate extends WebSocketMessage {
  type: 'order-status';
  data: {
    orderId: number;
    status: string;
    customerId: number;
    totalAmount: number;
  };
}

export interface AdminNotification extends WebSocketMessage {
  type: 'admin-notification';
  data: {
    targetRole: 'ADMIN' | 'PHARMACIST' | 'WAREHOUSE_MANAGER' | 'CUSTOMER' | 'ALL';
    actionRequired: boolean;
    actionType?: string;
  };
}

export interface WebSocketOptions {
  url?: string;
  reconnectInterval?: number;
  maxReconnectAttempts?: number;
  heartbeatInterval?: number;
  debug?: boolean;
}

export interface WebSocketMessage_Old {
  id: string;
  type: string;
  timestamp: string;
  [key: string]: any;
}
