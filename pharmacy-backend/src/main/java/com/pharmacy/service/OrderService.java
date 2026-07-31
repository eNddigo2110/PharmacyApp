package com.pharmacy.service;

import com.pharmacy.dto.OrderDTO;
import com.pharmacy.dto.OrderItemDTO;
import com.pharmacy.dto.request.CreateOrderRequest;
import com.pharmacy.entity.*;
import com.pharmacy.exception.ResourceNotFoundException;
import com.pharmacy.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;
    private final DrugRepository drugRepository;
    private final InventoryRepository inventoryRepository;

    @Transactional
    public OrderDTO createOrder(Long userId, CreateOrderRequest request) {
        log.info("Creating order for user: {} with {} items", userId, request.getItems().size());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Validate stock availability BEFORE creating order
        validateStockAvailability(request.getItems());

        // Calculate total price from items
        BigDecimal totalPrice = BigDecimal.ZERO;

        Order order = Order.builder()
                .user(user)
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.PENDING)
                .notes(request.getNotes())
                .totalPrice(totalPrice)
                .build();

        Order saved = orderRepository.save(order);
        log.info("Order created: {}", saved.getId());

        // Add items to order
        BigDecimal calculatedTotal = BigDecimal.ZERO;
        if (request.getItems() != null && !request.getItems().isEmpty()) {
            for (CreateOrderRequest.OrderItemRequest itemRequest : request.getItems()) {
                Drug drug = drugRepository.findById(itemRequest.getDrugId())
                        .orElseThrow(() -> new ResourceNotFoundException("Drug not found: " + itemRequest.getDrugId()));

                BigDecimal itemTotal = itemRequest.getUnitPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity()));
                
                OrderItem orderItem = OrderItem.builder()
                        .order(saved)
                        .drug(drug)
                        .quantity(itemRequest.getQuantity())
                        .unitPrice(itemRequest.getUnitPrice())
                        .totalPrice(itemTotal)
                        .build();

                orderItemRepository.save(orderItem);
                calculatedTotal = calculatedTotal.add(itemTotal);
                
                // Synchronize inventory - decrease stock
                updateInventoryAfterOrder(drug, itemRequest.getQuantity());
                
                log.info("Added item to order: drug={}, qty={}", itemRequest.getDrugId(), itemRequest.getQuantity());
            }
        }

        // Update order total price
        saved.setTotalPrice(calculatedTotal);
        orderRepository.save(saved);

        log.info("Order finalized with total: {}", calculatedTotal);
        return toOrderDTO(saved);
    }

    public OrderDTO getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        return toOrderDTO(order);
    }

    public List<OrderDTO> getUserOrders(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return orderRepository.findByUser(user).stream()
                .map(this::toOrderDTO)
                .collect(Collectors.toList());
    }

    public List<OrderDTO> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::toOrderDTO)
                .collect(Collectors.toList());
    }

    public List<OrderDTO> getOrdersByStatus(OrderStatus status) {
        Long currentUserId = getCurrentUserId();
        return orderRepository.findByStatus(status).stream()
                .filter(order -> order.getUser().getId().equals(currentUserId))
                .map(this::toOrderDTO)
                .collect(Collectors.toList());
    }

    public Long getPendingOrdersCount() {
        Long currentUserId = getCurrentUserId();
        return orderRepository.findByStatus(OrderStatus.PENDING).stream()
                .filter(order -> order.getUser().getId().equals(currentUserId))
                .count();
    }

    @Transactional
    public OrderDTO updateOrderStatus(Long orderId, OrderStatus newStatus) {
        log.info("Updating order {} status to {}", orderId, newStatus);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        order.setStatus(newStatus);
        Order updated = orderRepository.save(order);

        log.info("Order status updated: {}", orderId);
        return toOrderDTO(updated);
    }

    @Transactional
    public void deleteOrder(Long id) {
        log.info("Deleting order: {}", id);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        orderRepository.delete(order);
    }

    @Transactional
    public void addItemToOrder(Long orderId, Long drugId, Integer quantity) {
        log.info("Adding drug {} to order {}", drugId, orderId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        Drug drug = drugRepository.findById(drugId)
                .orElseThrow(() -> new ResourceNotFoundException("Drug not found"));

        OrderItem item = OrderItem.builder()
                .order(order)
                .drug(drug)
                .quantity(quantity)
                .unitPrice(drug.getPrice())
                .totalPrice(drug.getPrice().multiply(BigDecimal.valueOf(quantity)))
                .build();

        orderItemRepository.save(item);

        // Recalculate total
        BigDecimal newTotal = order.getItems().stream()
                .map(OrderItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .add(item.getTotalPrice());

        order.setTotalPrice(newTotal);
        orderRepository.save(order);

        log.info("Item added to order: {}", orderId);
    }

    private OrderDTO toOrderDTO(Order order) {
        List<OrderItemDTO> items = order.getItems().stream()
                .map(this::toOrderItemDTO)
                .collect(Collectors.toList());

        Double totalPrice = null;
        if (order.getTotalPrice() != null) {
            totalPrice = order.getTotalPrice().doubleValue();
        }

        return OrderDTO.builder()
                .id(order.getId())
                .userId(order.getUser().getId())
                .userEmail(order.getUser().getEmail())
                .orderDate(order.getOrderDate())
                .status(order.getStatus().name())
                .totalPrice(totalPrice)
                .notes(order.getNotes())
                .items(items)
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }

    private OrderItemDTO toOrderItemDTO(OrderItem item) {
        Double unitPrice = null;
        Double totalPrice = null;
        
        if (item.getUnitPrice() != null) {
            unitPrice = item.getUnitPrice().doubleValue();
        }
        if (item.getTotalPrice() != null) {
            totalPrice = item.getTotalPrice().doubleValue();
        }

        return OrderItemDTO.builder()
                .id(item.getId())
                .orderId(item.getOrder().getId())
                .drugId(item.getDrug().getId())
                .drugName(item.getDrug().getName())
                .quantity(item.getQuantity())
                .unitPrice(unitPrice)
                .totalPrice(totalPrice)
                .createdAt(item.getCreatedAt())
                .build();
    }

    /**
     * Validate that requested quantities are available in inventory
     * Throws exception if any item exceeds available stock
     */
    private void validateStockAvailability(List<CreateOrderRequest.OrderItemRequest> items) {
        for (CreateOrderRequest.OrderItemRequest itemRequest : items) {
            Drug drug = drugRepository.findById(itemRequest.getDrugId())
                    .orElseThrow(() -> new ResourceNotFoundException("Drug not found: " + itemRequest.getDrugId()));

            // Get total available stock across all pharmacies for this drug
            int totalAvailable = inventoryRepository.findByDrug(drug).stream()
                    .mapToInt(Inventory::getQuantity)
                    .sum();

            if (itemRequest.getQuantity() > totalAvailable) {
                String errorMsg = String.format(
                        "Недостаточно товара '%s' на складе. Запрашиваемое количество: %d, Доступно: %d",
                        drug.getName(), itemRequest.getQuantity(), totalAvailable
                );
                log.warn("Stock validation failed: {}", errorMsg);
                throw new IllegalArgumentException(errorMsg);
            }

            log.info("Stock validation passed for drug {}: requested={}, available={}", 
                    itemRequest.getDrugId(), itemRequest.getQuantity(), totalAvailable);
        }
    }

    /**
     * Synchronize inventory after order creation
     * Decreases available quantity and logs out-of-stock situations
     */
    private void updateInventoryAfterOrder(Drug drug, Integer orderedQuantity) {
        List<Inventory> inventories = inventoryRepository.findByDrug(drug);
        
        if (inventories.isEmpty()) {
            log.warn("No inventory records found for drug: {}", drug.getId());
            return;
        }

        // Allocate quantity from first pharmacy with available stock
        int remainingQuantity = orderedQuantity;
        
        for (Inventory inventory : inventories) {
            if (remainingQuantity <= 0) break;
            
            int currentQuantity = inventory.getQuantity();
            int deductQuantity = Math.min(remainingQuantity, currentQuantity);
            
            // Update inventory
            inventory.setQuantity(currentQuantity - deductQuantity);
            inventory.setLastUpdated(LocalDateTime.now());
            inventoryRepository.save(inventory);
            
            remainingQuantity -= deductQuantity;
            
            log.info("Inventory updated: drug={}, pharmacy={}, quantity: {} -> {}", 
                    drug.getId(), inventory.getPharmacy().getId(), currentQuantity, inventory.getQuantity());
            
            // Alert admin if stock becomes low or negative
            if (inventory.getQuantity() < inventory.getMinThreshold()) {
                log.warn("LOW STOCK ALERT: Drug '{}' at pharmacy '{}' now has {} units (min threshold: {})",
                        drug.getName(), inventory.getPharmacy().getName(), 
                        inventory.getQuantity(), inventory.getMinThreshold());
            }
        }
        
        // Log if unfulfilled demand
        if (remainingQuantity > 0) {
            log.error("UNFULFILLED DEMAND: Drug '{}' - ordered {} units but only {} available",
                    drug.getName(), orderedQuantity, (orderedQuantity - remainingQuantity));
        }
    }

    /**
     * Get current authenticated user ID from SecurityContext
     */
    private Long getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()) {
                String email = authentication.getName();
                User user = userRepository.findByEmail(email)
                        .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));
                return user.getId();
            }
        } catch (Exception e) {
            log.debug("Could not get current user from SecurityContext: {}", e.getMessage());
        }
        throw new IllegalStateException("No authenticated user found in SecurityContext");
    }
}
