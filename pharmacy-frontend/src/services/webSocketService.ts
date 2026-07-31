/**
 * WebSocket Service
 * Manages STOMP connection for real-time notifications
 */

import { Client, StompSubscription, IMessage } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { WebSocketMessage, NotificationSeverity, Notification } from '../types/WebSocket';

type MessageHandler = (message: WebSocketMessage) => void;

interface QueuedMessage {
  timestamp: number;
  message: WebSocketMessage;
}

class WebSocketService {
  private client: Client | null = null;
  private subscriptions: Map<string, StompSubscription> = new Map();
  private messageHandlers: Map<string, MessageHandler[]> = new Map();
  private messageQueue: QueuedMessage[] = [];
  private reconnectAttempts: number = 0;
  private maxReconnectAttempts: number = 10;
  private reconnectInterval: number = 1000; // Start with 1 second
  private maxReconnectInterval: number = 30000; // Max 30 seconds
  private isManuallyDisconnected: boolean = false;
  private connectionStatusHandlers: ((status: string) => void)[] = [];
  private debug: boolean = false;

  private readonly WS_URL = 'ws://localhost:8080/ws';
  private readonly TOPICS = {
    INVENTORY_ALERTS: '/topic/inventory-alerts',
    ORDER_STATUS: '/topic/order-status',
    ADMIN_NOTIFICATIONS: '/topic/admin-notifications',
  };

  constructor(debug: boolean = false) {
    this.debug = debug;
  }

  /**
   * Log messages with [WebSocket] prefix
   */
  private log(message: string, data?: any): void {
    if (this.debug) {
      console.log(`[WebSocket] ${message}`, data || '');
    }
  }

  /**
   * Log errors with [WebSocket Error] prefix
   */
  private logError(message: string, error?: any): void {
    console.error(`[WebSocket Error] ${message}`, error || '');
  }

  /**
   * Notify connection status handlers
   */
  private notifyConnectionStatus(status: string): void {
    this.connectionStatusHandlers.forEach((handler) => handler(status));
  }

  /**
   * Register a handler for connection status changes
   */
  public onConnectionStatusChange(handler: (status: string) => void): () => void {
    this.connectionStatusHandlers.push(handler);
    return () => {
      this.connectionStatusHandlers = this.connectionStatusHandlers.filter((h) => h !== handler);
    };
  }

  /**
   * Connect to WebSocket server
   */
  public connect(): Promise<void> {
    return new Promise((resolve, reject) => {
      if (this.client && this.client.active) {
        this.log('Already connected');
        resolve();
        return;
      }

      this.isManuallyDisconnected = false;
      this.notifyConnectionStatus('connecting');

      const socket = new SockJS(this.WS_URL);
      this.client = new Client({
        webSocketFactory: () => socket,
        reconnectDelay: 5000,
        heartbeatIncoming: 4000,
        heartbeatOutgoing: 4000,
        debug: (str: string) => {
          if (this.debug) {
            console.debug(`[WebSocket STOMP] ${str}`);
          }
        },
      });

      this.client.onConnect = () => {
        this.log('Connected to WebSocket server');
        this.notifyConnectionStatus('connected');
        this.reconnectAttempts = 0;
        this.reconnectInterval = 1000;

        // Process queued messages
        this.processMessageQueue();

        resolve();
      };

      this.client.onStompError = (frame) => {
        this.logError('STOMP error:', frame);
        this.notifyConnectionStatus('error');
        reject(new Error(`STOMP error: ${frame.body}`));
      };

      this.client.onDisconnect = () => {
        this.log('Disconnected from WebSocket server');
        if (!this.isManuallyDisconnected) {
          this.notifyConnectionStatus('disconnected');
          this.attemptReconnect();
        }
      };

      this.client.onWebSocketError = (error: Event) => {
        this.logError('WebSocket error:', error);
        this.notifyConnectionStatus('error');
        reject(error);
      };

      try {
        this.client.activate();
      } catch (error) {
        this.logError('Failed to activate STOMP client', error);
        reject(error);
      }
    });
  }

  /**
   * Disconnect from WebSocket server
   */
  public disconnect(): Promise<void> {
    return new Promise((resolve) => {
      this.isManuallyDisconnected = true;
      this.log('Disconnecting from WebSocket server');

      // Unsubscribe from all topics
      this.subscriptions.forEach((subscription) => {
        subscription.unsubscribe();
      });
      this.subscriptions.clear();

      if (this.client && this.client.active) {
        this.client.deactivate().then(() => {
          this.notifyConnectionStatus('disconnected');
          this.log('Disconnected successfully');
          resolve();
        });
      } else {
        resolve();
      }
    });
  }

  /**
   * Subscribe to a specific topic
   */
  public subscribe(
    topic: string,
    handler: (message: WebSocketMessage) => void
  ): () => void {
    if (!this.client || !this.client.active) {
      this.logError(`Cannot subscribe to ${topic}: not connected`);
      return () => {};
    }

    this.log(`Subscribing to ${topic}`);

    const subscription = this.client.subscribe(topic, (message: IMessage) => {
      try {
        const body = JSON.parse(message.body);
        this.log(`Message received from ${topic}:`, body);

        // Validate message structure
        if (!this.isValidMessage(body)) {
          this.logError(`Invalid message format from ${topic}:`, body);
          return;
        }

        handler(body as WebSocketMessage);

        // Call registered handlers for this message type
        const handlers = this.messageHandlers.get(body.type) || [];
        handlers.forEach((h) => h(body as WebSocketMessage));
      } catch (error) {
        this.logError(`Error processing message from ${topic}`, error);
      }
    });

    // Store subscription for cleanup
    this.subscriptions.set(topic, subscription);

    // Return unsubscribe function
    return () => {
      this.unsubscribe(topic);
    };
  }

  /**
   * Unsubscribe from a specific topic
   */
  public unsubscribe(topic: string): void {
    const subscription = this.subscriptions.get(topic);
    if (subscription) {
      this.log(`Unsubscribing from ${topic}`);
      subscription.unsubscribe();
      this.subscriptions.delete(topic);
    }
  }

  /**
   * Register a handler for a specific message type
   */
  public onMessage(
    messageType: string,
    handler: (message: WebSocketMessage) => void
  ): () => void {
    if (!this.messageHandlers.has(messageType)) {
      this.messageHandlers.set(messageType, []);
    }
    this.messageHandlers.get(messageType)!.push(handler);

    // Return unregister function
    return () => {
      const handlers = this.messageHandlers.get(messageType) || [];
      const index = handlers.indexOf(handler);
      if (index > -1) {
        handlers.splice(index, 1);
      }
    };
  }

  /**
   * Subscribe to all notification topics
   */
  public subscribeToAllTopics(handler: (message: WebSocketMessage) => void): () => void {
    const unsubscribers: Array<() => void> = [];

    Object.values(this.TOPICS).forEach((topic) => {
      unsubscribers.push(this.subscribe(topic, handler));
    });

    return () => {
      unsubscribers.forEach((unsub) => unsub());
    };
  }

  /**
   * Get current connection status
   */
  public isConnected(): boolean {
    return this.client?.active || false;
  }

  /**
   * Queue a message for later delivery if disconnected
   */
  private queueMessage(message: WebSocketMessage): void {
    this.log('Queuing message for later delivery:', message);
    this.messageQueue.push({
      timestamp: Date.now(),
      message,
    });

    // Keep queue size reasonable (max 100 messages)
    if (this.messageQueue.length > 100) {
      this.messageQueue.shift();
    }
  }

  /**
   * Process queued messages when connection is restored
   */
  private processMessageQueue(): void {
    if (this.messageQueue.length === 0) {
      return;
    }

    this.log(`Processing ${this.messageQueue.length} queued messages`);
    const queue = [...this.messageQueue];
    this.messageQueue = [];

    queue.forEach(({ message }) => {
      const handlers = this.messageHandlers.get(message.type) || [];
      handlers.forEach((handler) => {
        try {
          handler(message);
        } catch (error) {
          this.logError('Error processing queued message', error);
        }
      });
    });
  }

  /**
   * Attempt to reconnect with exponential backoff
   */
  private attemptReconnect(): void {
    if (this.isManuallyDisconnected) {
      return;
    }

    if (this.reconnectAttempts >= this.maxReconnectAttempts) {
      this.logError(
        `Failed to reconnect after ${this.maxReconnectAttempts} attempts`
      );
      this.notifyConnectionStatus('error');
      return;
    }

    this.reconnectAttempts++;
    const delay = Math.min(
      this.reconnectInterval * Math.pow(2, this.reconnectAttempts - 1),
      this.maxReconnectInterval
    );

    this.log(
      `Reconnecting in ${delay}ms (attempt ${this.reconnectAttempts}/${this.maxReconnectAttempts})`
    );
    this.notifyConnectionStatus('reconnecting');

    setTimeout(() => {
      this.connect().catch((error) => {
        this.logError('Reconnection failed', error);
      });
    }, delay);
  }

  /**
   * Validate message structure
   */
  private isValidMessage(message: any): boolean {
    return (
      message &&
      typeof message === 'object' &&
      message.type &&
      message.title &&
      message.message &&
      message.severity &&
      message.timestamp
    );
  }

  /**
   * Get topics configuration
   */
  public getTopics() {
    return { ...this.TOPICS };
  }

  /**
   * Get message queue size
   */
  public getQueueSize(): number {
    return this.messageQueue.length;
  }

  /**
   * Get subscription count
   */
  public getSubscriptionCount(): number {
    return this.subscriptions.size;
  }

  /**
   * Get reconnection attempts count
   */
  public getReconnectAttempts(): number {
    return this.reconnectAttempts;
  }
}

// Create singleton instance
export const webSocketService = new WebSocketService(false);

export default webSocketService;
