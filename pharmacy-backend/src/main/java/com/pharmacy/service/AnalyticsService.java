package com.pharmacy.service;

import com.pharmacy.entity.*;
import com.pharmacy.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for generating analytics and reports
 * UC10: Отчёты по складу
 * UC14: Статистика продаж
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnalyticsService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final InventoryRepository inventoryRepository;

    /**
     * UC10: Get inventory report summary
     */
    public Map<String, Object> getInventoryReport() {
        log.info("Generating inventory report");
        
        List<Inventory> allInventory = inventoryRepository.findAll();
        
        long totalItems = allInventory.size();
        long lowStockCount = allInventory.stream()
                .filter(inv -> inv.getQuantity() < inv.getMinThreshold())
                .count();
        long overStockCount = allInventory.stream()
                .filter(inv -> inv.getQuantity() > inv.getMaxThreshold())
                .count();
        long normalStockCount = totalItems - lowStockCount - overStockCount;
        
        Double totalValue = allInventory.stream()
                .mapToDouble(inv -> inv.getQuantity() * 
                        (inv.getDrug().getPrice() != null ? inv.getDrug().getPrice().doubleValue() : 0.0))
                .sum();
        
        Integer totalQuantity = allInventory.stream()
                .mapToInt(Inventory::getQuantity)
                .sum();
        
        double averageQuantity = allInventory.isEmpty() ? 0 : 
                (double) totalQuantity / allInventory.size();
        
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("totalItems", totalItems);
        report.put("lowStockCount", lowStockCount);
        report.put("overStockCount", overStockCount);
        report.put("normalStockCount", normalStockCount);
        report.put("totalInventoryValue", String.format("%.2f", totalValue));
        report.put("totalQuantity", totalQuantity);
        report.put("averageQuantity", String.format("%.2f", averageQuantity));
        
        return report;
    }

    /**
     * UC10: Get low stock items report
     */
    public List<Map<String, Object>> getLowStockReport() {
        log.info("Generating low stock report");
        
        return inventoryRepository.findLowStockItems().stream()
                .map(inv -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", inv.getId());
                    item.put("drugName", inv.getDrug().getName());
                    item.put("pharmacy", inv.getPharmacy().getName());
                    item.put("currentQuantity", inv.getQuantity());
                    item.put("minimumThreshold", inv.getMinThreshold());
                    item.put("deficitQuantity", inv.getMinThreshold() - inv.getQuantity());
                    return item;
                })
                .collect(Collectors.toList());
    }

    /**
     * UC14: Get sales statistics by day
     */
    public Map<LocalDate, BigDecimal> getSalesByDay(LocalDate startDate, LocalDate endDate) {
        log.info("Generating sales report: {} to {}", startDate, endDate);
        
        List<Order> orders = orderRepository.findAll().stream()
                .filter(o -> {
                    LocalDateTime orderTime = o.getCreatedAt();
                    LocalDate orderDate = orderTime.toLocalDate();
                    return !orderDate.isBefore(startDate) && !orderDate.isAfter(endDate);
                })
                .collect(Collectors.toList());
        
        return orders.stream()
                .collect(Collectors.groupingBy(
                        o -> o.getCreatedAt().toLocalDate(),
                        Collectors.mapping(
                                Order::getTotalPrice,
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)
                        )
                ));
    }

    /**
     * UC14: Get top selling drugs
     */
    public List<Map<String, Object>> getTopSellingDrugs(int limit) {
        log.info("Getting top {} selling drugs", limit);
        
        List<OrderItem> allOrderItems = orderItemRepository.findAll();
        
        return allOrderItems.stream()
                .collect(Collectors.groupingBy(
                        oi -> oi.getDrug().getName(),
                        Collectors.summingInt(OrderItem::getQuantity)
                ))
                .entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(limit)
                .map(entry -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("drugName", entry.getKey());
                    item.put("totalQuantitySold", entry.getValue());
                    return item;
                })
                .collect(Collectors.toList());
    }

    /**
     * UC14: Get sales by category
     */
    public List<Map<String, Object>> getSalesByCategory() {
        log.info("Generating sales by category report");
        
        List<OrderItem> allOrderItems = orderItemRepository.findAll();
        
        return allOrderItems.stream()
                .collect(Collectors.groupingBy(
                        oi -> oi.getDrug().getCategory().getName(),
                        Collectors.summingInt(OrderItem::getQuantity)
                ))
                .entrySet().stream()
                .map(entry -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("category", entry.getKey());
                    item.put("totalQuantitySold", entry.getValue());
                    return item;
                })
                .sorted((a, b) -> ((Integer) b.get("totalQuantitySold"))
                        .compareTo((Integer) a.get("totalQuantitySold")))
                .collect(Collectors.toList());
    }

    /**
     * UC14: Get total revenue
     */
    public Map<String, Object> getRevenueStats() {
        log.info("Calculating revenue statistics");
        
        List<Order> allOrders = orderRepository.findAll();
        
        BigDecimal totalRevenue = allOrders.stream()
                .map(Order::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        double averageOrderValue = allOrders.isEmpty() ? 0 : 
                totalRevenue.doubleValue() / allOrders.size();
        
        BigDecimal maxOrder = allOrders.stream()
                .map(Order::getTotalPrice)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalRevenue", totalRevenue.toPlainString());
        stats.put("totalOrders", allOrders.size());
        stats.put("averageOrderValue", String.format("%.2f", averageOrderValue));
        stats.put("maxOrderValue", maxOrder.toPlainString());
        
        return stats;
    }

    /**
     * Get comprehensive analytics dashboard
     */
    public Map<String, Object> getComprehensiveDashboard() {
        log.info("Generating comprehensive analytics dashboard");
        
        Map<String, Object> dashboard = new LinkedHashMap<>();
        dashboard.put("inventory", getInventoryReport());
        dashboard.put("lowStock", getLowStockReport());
        dashboard.put("topSellingDrugs", getTopSellingDrugs(10));
        dashboard.put("salesByCategory", getSalesByCategory());
        dashboard.put("revenueStats", getRevenueStats());
        
        return dashboard;
    }
}
