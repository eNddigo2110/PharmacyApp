package com.pharmacy.listener;

import com.pharmacy.dto.WebSocketMessage;
import com.pharmacy.entity.Order;
import com.pharmacy.entity.OrderStatus;
import com.pharmacy.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Event listener for order-related events.
 * Listens for order creations and state changes, then sends appropriate notifications.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventListener {

    private final NotificationService notificationService;

    /**
     * Listen to order status change events
     * This method is called when an order status is updated
     */
    @EventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onOrderStatusChanged(OrderStatusChangedEvent event) {
        log.info("Order status changed event received - Order ID: {}, Status: {}", 
                 event.getOrderId(), event.getNewStatus());
        
        OrderStatus newStatus = event.getNewStatus();
        Long userId = event.getUserId();
        
        try {
            String message = buildOrderStatusMessage(newStatus);
            WebSocketMessage.Severity severity = determineOrderSeverity(newStatus);
            
            notificationService.sendOrderStatusUpdate(
                event.getOrderId(),
                message,
                severity,
                userId
            );
            
            log.debug("Order status notification sent for order: {}", event.getOrderId());
        } catch (Exception e) {
            log.error("Error sending order status notification for order: {}", event.getOrderId(), e);
        }
    }

    /**
     * Listen to order created events
     * This method is called when a new order is created
     */
    @EventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onOrderCreated(OrderCreatedEvent event) {
        log.info("New order created - Order ID: {}, User ID: {}", event.getOrderId(), event.getUserId());
        
        try {
            // Send notification to customer
            String customerMessage = String.format(
                "Your order #%d has been created successfully. Total: $%.2f",
                event.getOrderId(), event.getTotalPrice()
            );
            
            notificationService.sendOrderStatusUpdate(
                event.getOrderId(),
                customerMessage,
                WebSocketMessage.Severity.INFO,
                event.getUserId()
            );
            
            // Send notification to admin
            String adminMessage = String.format(
                "New order #%d created by user %d. Total: $%.2f",
                event.getOrderId(), event.getUserId(), event.getTotalPrice()
            );
            
            notificationService.sendAdminNotification(
                adminMessage,
                WebSocketMessage.Severity.NORMAL
            );
            
            // Check inventory impact and send alerts if necessary
            checkInventoryImpact(event);
            
            log.debug("Order creation notifications sent for order: {}", event.getOrderId());
        } catch (Exception e) {
            log.error("Error processing order creation event for order: {}", event.getOrderId(), e);
        }
    }

    /**
     * Check if the order impacts inventory levels and send alerts
     */
    private void checkInventoryImpact(OrderCreatedEvent event) {
        try {
            // This method would check inventory levels after order creation
            // and send inventory alerts if stock falls below thresholds
            
            // Example: If items being ordered would cause inventory to drop below critical level
            if (event.getHasInventoryImpact()) {
                String inventoryMessage = String.format(
                    "Order #%d may impact inventory levels. Items have been reserved.",
                    event.getOrderId()
                );
                
                notificationService.sendInventoryAlert(
                    event.getPharmacyId(),
                    event.getPharmacyId(),
                    inventoryMessage,
                    WebSocketMessage.Severity.HIGH
                );
                
                log.debug("Inventory alert sent for order: {}", event.getOrderId());
            }
        } catch (Exception e) {
            log.warn("Error checking inventory impact for order: {}", event.getOrderId(), e);
        }
    }

    /**
     * Build a human-readable message for order status
     */
    private String buildOrderStatusMessage(OrderStatus status) {
        return switch (status) {
            case PENDING -> "Your order has been received and is being processed.";
            case CONFIRMED -> "Your order has been confirmed and will be prepared soon.";
            case SHIPPED -> "Your order has been shipped and is on its way!";
            case DELIVERED -> "Your order has been delivered. Thank you for your purchase!";
            case CANCELLED -> "Your order has been cancelled.";
            case RETURNED -> "Your order return has been processed.";
        };
    }

    /**
     * Determine the severity level based on order status
     */
    private WebSocketMessage.Severity determineOrderSeverity(OrderStatus status) {
        return switch (status) {
            case PENDING, CONFIRMED -> WebSocketMessage.Severity.NORMAL;
            case SHIPPED, DELIVERED -> WebSocketMessage.Severity.INFO;
            case CANCELLED, RETURNED -> WebSocketMessage.Severity.HIGH;
        };
    }

    /**
     * Event class for order status changes
     */
    public static class OrderStatusChangedEvent {
        private final Long orderId;
        private final Order order;
        private final OrderStatus oldStatus;
        private final OrderStatus newStatus;
        private final Long userId;
        private final Long timestamp;

        public OrderStatusChangedEvent(Long orderId, Order order, OrderStatus oldStatus, 
                                       OrderStatus newStatus, Long userId) {
            this.orderId = orderId;
            this.order = order;
            this.oldStatus = oldStatus;
            this.newStatus = newStatus;
            this.userId = userId;
            this.timestamp = System.currentTimeMillis();
        }

        public Long getOrderId() { return orderId; }
        public Order getOrder() { return order; }
        public OrderStatus getOldStatus() { return oldStatus; }
        public OrderStatus getNewStatus() { return newStatus; }
        public Long getUserId() { return userId; }
        public Long getTimestamp() { return timestamp; }
    }

    /**
     * Event class for new order creation
     */
    public static class OrderCreatedEvent {
        private final Long orderId;
        private final Long userId;
        private final Double totalPrice;
        private final Long pharmacyId;
        private final Boolean hasInventoryImpact;
        private final Long timestamp;

        public OrderCreatedEvent(Long orderId, Long userId, Double totalPrice, Long pharmacyId) {
            this(orderId, userId, totalPrice, pharmacyId, false);
        }

        public OrderCreatedEvent(Long orderId, Long userId, Double totalPrice, Long pharmacyId, 
                                Boolean hasInventoryImpact) {
            this.orderId = orderId;
            this.userId = userId;
            this.totalPrice = totalPrice;
            this.pharmacyId = pharmacyId;
            this.hasInventoryImpact = hasInventoryImpact;
            this.timestamp = System.currentTimeMillis();
        }

        public Long getOrderId() { return orderId; }
        public Long getUserId() { return userId; }
        public Double getTotalPrice() { return totalPrice; }
        public Long getPharmacyId() { return pharmacyId; }
        public Boolean getHasInventoryImpact() { return hasInventoryImpact; }
        public Long getTimestamp() { return timestamp; }
    }
}
