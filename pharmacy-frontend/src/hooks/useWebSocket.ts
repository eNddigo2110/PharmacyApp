/**
 * useWebSocket Hook
 * React hook for WebSocket connection management
 */

import { useEffect, useRef, useCallback, useState, useId } from 'react';
import { webSocketService } from '../services/webSocketService';
import { WebSocketMessage, ConnectionStatus } from '../types/WebSocket';

interface UseWebSocketOptions {
  autoConnect?: boolean;
  autoSubscribe?: boolean;
}

export const useWebSocket = (options: UseWebSocketOptions = {}) => {
  const { autoConnect = true, autoSubscribe = true } = options;

  const [connectionStatus, setConnectionStatus] = useState<ConnectionStatus>('disconnected');
  const subscriptionsRef = useRef<Array<() => void>>([]);
  const statusUnsubscribeRef = useRef<(() => void) | null>(null);
  const hookIdRef = useRef(useId());

  // Connect to WebSocket
  const connect = useCallback(async () => {
    try {
      setConnectionStatus('connecting');
      await webSocketService.connect();
      setConnectionStatus('connected');
    } catch (error) {
      console.error('[useWebSocket] Connection error:', error);
      setConnectionStatus('error');
    }
  }, []);

  // Disconnect from WebSocket
  const disconnect = useCallback(async () => {
    try {
      // Unsubscribe from all topics
      subscriptionsRef.current.forEach((unsub) => unsub());
      subscriptionsRef.current = [];

      await webSocketService.disconnect();
      setConnectionStatus('disconnected');
    } catch (error) {
      console.error('[useWebSocket] Disconnection error:', error);
      setConnectionStatus('error');
    }
  }, []);

  // Subscribe to a topic
  const subscribe = useCallback(
    (topic: string, handler: (message: WebSocketMessage) => void) => {
      if (!webSocketService.isConnected()) {
        console.warn(`[useWebSocket] Not connected. Cannot subscribe to ${topic}`);
        return () => {};
      }

      const unsubscribe = webSocketService.subscribe(topic, handler);
      subscriptionsRef.current.push(unsubscribe);

      return () => {
        unsubscribe();
        subscriptionsRef.current = subscriptionsRef.current.filter((u) => u !== unsubscribe);
      };
    },
    []
  );

  // Subscribe to all topics
  const subscribeToAll = useCallback((handler: (message: WebSocketMessage) => void) => {
    if (!webSocketService.isConnected()) {
      console.warn('[useWebSocket] Not connected. Cannot subscribe to all topics');
      return () => {};
    }

    const unsubscribe = webSocketService.subscribeToAllTopics(handler);
    subscriptionsRef.current.push(unsubscribe);

    return () => {
      unsubscribe();
      subscriptionsRef.current = subscriptionsRef.current.filter((u) => u !== unsubscribe);
    };
  }, []);

  // Register message type handler
  const onMessage = useCallback(
    (messageType: string, handler: (message: WebSocketMessage) => void) => {
      const unregister = webSocketService.onMessage(messageType, handler);
      subscriptionsRef.current.push(unregister);

      return () => {
        unregister();
        subscriptionsRef.current = subscriptionsRef.current.filter((u) => u !== unregister);
      };
    },
    []
  );

  // Setup auto-connect and status monitoring
  useEffect(() => {
    console.log(`[useWebSocket-${hookIdRef.current}] Mounting hook`);

    // Setup connection status listener
    const unsubscribeStatus = webSocketService.onConnectionStatusChange(
      (status: string) => {
        console.log(`[useWebSocket-${hookIdRef.current}] Status changed to: ${status}`);
        setConnectionStatus(status as ConnectionStatus);
      }
    );
    statusUnsubscribeRef.current = unsubscribeStatus;

    // Auto-connect if enabled
    if (autoConnect && !webSocketService.isConnected()) {
      connect();
    } else if (webSocketService.isConnected()) {
      setConnectionStatus('connected');
    }

    // Cleanup
    return () => {
      console.log(`[useWebSocket-${hookIdRef.current}] Cleaning up hook`);

      // Unsubscribe from all topics
      subscriptionsRef.current.forEach((unsub) => unsub());
      subscriptionsRef.current = [];

      // Unsubscribe from status changes
      if (statusUnsubscribeRef.current) {
        statusUnsubscribeRef.current();
      }
    };
  }, [autoConnect, connect]);

  return {
    connectionStatus,
    connect,
    disconnect,
    subscribe,
    subscribeToAll,
    onMessage,
    isConnected: webSocketService.isConnected(),
  };
};

export default useWebSocket;
