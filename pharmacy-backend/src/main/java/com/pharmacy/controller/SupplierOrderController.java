package com.pharmacy.controller;

import com.pharmacy.dto.SupplierOrderDTO;
import com.pharmacy.entity.SupplierOrder;
import com.pharmacy.exception.ResourceNotFoundException;
import com.pharmacy.repository.SupplierOrderRepository;
import com.pharmacy.service.AutoReorderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * REST Controller for Supplier Order management
 * Provides endpoints for admin users to manage purchase orders
 */
@Slf4j
@RestController
@RequestMapping("/v1/supplier-orders")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class SupplierOrderController {

    private final SupplierOrderRepository supplierOrderRepository;
    private final AutoReorderService autoReorderService;

    /**
     * Get all supplier orders
     */
    @GetMapping
    public ResponseEntity<List<SupplierOrderDTO>> getAllOrders(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String orderType) {
        log.info("Getting all supplier orders - status: {}, orderType: {}", status, orderType);

        List<SupplierOrder> orders;

        if (status != null && !status.isEmpty() && orderType != null && !orderType.isEmpty()) {
            SupplierOrder.SupplierOrderStatus statusEnum = SupplierOrder.SupplierOrderStatus.valueOf(status);
            SupplierOrder.OrderType typeEnum = SupplierOrder.OrderType.valueOf(orderType);
            orders = supplierOrderRepository.findByStatusAndOrderType(statusEnum, typeEnum);
        } else if (status != null && !status.isEmpty()) {
            SupplierOrder.SupplierOrderStatus statusEnum = SupplierOrder.SupplierOrderStatus.valueOf(status);
            orders = supplierOrderRepository.findByStatus(statusEnum);
        } else {
            orders = supplierOrderRepository.findAll();
        }

        List<SupplierOrderDTO> dtos = orders.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    /**
     * Get supplier order by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<SupplierOrderDTO> getOrderById(@PathVariable Long id) {
        log.info("Getting supplier order: {}", id);

        SupplierOrder order = supplierOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier order not found: " + id));

        return ResponseEntity.ok(convertToDTO(order));
    }

    /**
     * Get pending orders (not yet confirmed)
     */
    @GetMapping("/status/pending")
    public ResponseEntity<List<SupplierOrderDTO>> getPendingOrders() {
        log.info("Getting pending supplier orders");

        List<SupplierOrder> orders = supplierOrderRepository.findByStatus(
                SupplierOrder.SupplierOrderStatus.PENDING
        );

        List<SupplierOrderDTO> dtos = orders.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    /**
     * Get automatic reorders
     */
    @GetMapping("/type/auto")
    public ResponseEntity<List<SupplierOrderDTO>> getAutoReorders() {
        log.info("Getting automatic reorder lists");

        List<SupplierOrder> orders = supplierOrderRepository.findByOrderType(
                SupplierOrder.OrderType.AUTOMATIC
        );

        List<SupplierOrderDTO> dtos = orders.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    /**
     * Confirm a pending order
     */
    @PostMapping("/{id}/confirm")
    public ResponseEntity<SupplierOrderDTO> confirmOrder(@PathVariable Long id) {
        log.info("Confirming supplier order: {}", id);

        SupplierOrder order = autoReorderService.confirmOrder(id);
        return ResponseEntity.ok(convertToDTO(order));
    }

    /**
     * Mark order as shipped
     */
    @PostMapping("/{id}/ship")
    public ResponseEntity<SupplierOrderDTO> shipOrder(
            @PathVariable Long id,
            @RequestParam(required = false) String trackingNumber) {
        log.info("Marking supplier order as shipped: {} trackingNumber: {}", id, trackingNumber);

        SupplierOrder order = autoReorderService.markAsShipped(id, trackingNumber);
        return ResponseEntity.ok(convertToDTO(order));
    }

    /**
     * Mark order as delivered and update inventory
     */
    @PostMapping("/{id}/deliver")
    public ResponseEntity<SupplierOrderDTO> deliverOrder(@PathVariable Long id) {
        log.info("Marking supplier order as delivered: {}", id);

        SupplierOrder order = autoReorderService.markAsDelivered(id);
        return ResponseEntity.ok(convertToDTO(order));
    }

    /**
     * Cancel an order
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<SupplierOrderDTO> cancelOrder(
            @PathVariable Long id,
            @RequestParam(required = false) String reason) {
        log.info("Cancelling supplier order: {}", id);

        SupplierOrder order = autoReorderService.cancelOrder(id, reason != null ? reason : "Cancelled by admin");
        return ResponseEntity.ok(convertToDTO(order));
    }

    /**
     * Update order notes/status
     */
    @PutMapping("/{id}")
    public ResponseEntity<SupplierOrderDTO> updateOrder(
            @PathVariable Long id,
            @RequestBody SupplierOrderDTO updateDTO) {
        log.info("Updating supplier order: {}", id);

        SupplierOrder order = supplierOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier order not found: " + id));

        if (updateDTO.getNotes() != null) {
            order.setNotes(updateDTO.getNotes());
        }
        if (updateDTO.getTrackingNumber() != null) {
            order.setTrackingNumber(updateDTO.getTrackingNumber());
        }

        SupplierOrder updated = supplierOrderRepository.save(order);
        return ResponseEntity.ok(convertToDTO(updated));
    }

    /**
     * Get auto-reorder statistics
     */
    @GetMapping("/statistics/auto")
    public ResponseEntity<Map<String, Object>> getAutoReorderStatistics(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {
        log.info("Getting auto-reorder statistics from: {}, to: {}", from, to);

        LocalDateTime fromDate = from != null && !from.isEmpty()
                ? LocalDateTime.parse(from)
                : LocalDateTime.now().minusMonths(1);

        LocalDateTime toDate = to != null && !to.isEmpty()
                ? LocalDateTime.parse(to)
                : LocalDateTime.now();

        Map<String, Object> stats = autoReorderService.getAutoReorderStatistics(fromDate, toDate);

        return ResponseEntity.ok(stats);
    }

    /**
     * Get orders by pharmacy
     */
    @GetMapping("/pharmacy/{pharmacyId}")
    public ResponseEntity<List<SupplierOrderDTO>> getOrdersByPharmacy(@PathVariable Long pharmacyId) {
        log.info("Getting supplier orders for pharmacy: {}", pharmacyId);

        List<SupplierOrder> orders = supplierOrderRepository.findByPharmacyId(pharmacyId);

        List<SupplierOrderDTO> dtos = orders.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    /**
     * Get orders by supplier
     */
    @GetMapping("/supplier/{supplierId}")
    public ResponseEntity<List<SupplierOrderDTO>> getOrdersBySupplier(@PathVariable Long supplierId) {
        log.info("Getting supplier orders from supplier: {}", supplierId);

        List<SupplierOrder> orders = supplierOrderRepository.findBySupplierId(supplierId);

        List<SupplierOrderDTO> dtos = orders.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    /**
     * Convert SupplierOrder entity to DTO
     */
    private SupplierOrderDTO convertToDTO(SupplierOrder order) {
        return SupplierOrderDTO.builder()
                .id(order.getId())
                .supplierId(order.getSupplier().getId())
                .supplierName(order.getSupplier().getName())
                .pharmacyId(order.getPharmacy().getId())
                .pharmacyName(order.getPharmacy().getName())
                .drugId(order.getDrug().getId())
                .drugName(order.getDrug().getName())
                .quantity(order.getQuantity())
                .unitPrice(order.getUnitPrice().doubleValue())
                .totalPrice(order.getTotalPrice().doubleValue())
                .orderDate(order.getOrderDate())
                .expectedDeliveryDate(order.getExpectedDeliveryDate())
                .actualDeliveryDate(order.getActualDeliveryDate())
                .status(order.getStatus().name())
                .orderType(order.getOrderType().name())
                .notes(order.getNotes())
                .trackingNumber(order.getTrackingNumber())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}
