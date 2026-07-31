package com.pharmacy.controller;

import com.pharmacy.dto.response.ApiResponse;
import com.pharmacy.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Analytics and Reports
 * Provides endpoints for generating inventory reports and sales statistics
 * UC10: Отчёты по складу
 * UC14: Статистика продаж
 */
@Slf4j
@RestController
@RequestMapping("/v1/analytics")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    /**
     * UC10: Get inventory report summary
     * Shows total items, low stock count, over stock count, inventory value
     */
    @GetMapping("/inventory")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getInventoryReport() {
        log.info("Fetching inventory report");
        Map<String, Object> report = analyticsService.getInventoryReport();
        return ResponseEntity.ok(ApiResponse.ok(report, "Inventory report generated"));
    }

    /**
     * UC10: Get low stock items report
     * Shows items that are below minimum threshold with deficit amount
     */
    @GetMapping("/inventory/low-stock")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getLowStockReport() {
        log.info("Fetching low stock report");
        List<Map<String, Object>> report = analyticsService.getLowStockReport();
        return ResponseEntity.ok(ApiResponse.ok(report, "Low stock report generated"));
    }

    /**
     * UC14: Get sales statistics by date range
     * Shows daily revenue for specified period
     */
    @GetMapping("/sales/daily")
    public ResponseEntity<ApiResponse<Map<LocalDate, ?>>> getSalesByDay(
            @RequestParam(defaultValue = "2024-01-01") String startDate,
            @RequestParam(defaultValue = "2024-12-31") String endDate) {
        log.info("Fetching sales by day: {} to {}", startDate, endDate);
        
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);
        
        Map<LocalDate, ?> salesByDay = analyticsService.getSalesByDay(start, end);
        return ResponseEntity.ok(ApiResponse.ok(salesByDay, "Daily sales report generated"));
    }

    /**
     * UC14: Get top selling drugs
     * Shows most sold drugs by quantity in descending order
     */
    @GetMapping("/sales/top-drugs")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getTopSellingDrugs(
            @RequestParam(defaultValue = "10") int limit) {
        log.info("Fetching top {} selling drugs", limit);
        List<Map<String, Object>> topDrugs = analyticsService.getTopSellingDrugs(limit);
        return ResponseEntity.ok(ApiResponse.ok(topDrugs, "Top selling drugs report generated"));
    }

    /**
     * UC14: Get sales breakdown by drug category
     * Shows quantity sold for each drug category
     */
    @GetMapping("/sales/by-category")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getSalesByCategory() {
        log.info("Fetching sales by category");
        List<Map<String, Object>> salesByCategory = analyticsService.getSalesByCategory();
        return ResponseEntity.ok(ApiResponse.ok(salesByCategory, "Sales by category report generated"));
    }

    /**
     * UC14: Get revenue statistics
     * Shows total revenue, average order value, max order value
     */
    @GetMapping("/sales/revenue")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRevenueStats() {
        log.info("Fetching revenue statistics");
        Map<String, Object> stats = analyticsService.getRevenueStats();
        return ResponseEntity.ok(ApiResponse.ok(stats, "Revenue statistics generated"));
    }

    /**
     * Get comprehensive analytics dashboard
     * Combines all analytics data into one endpoint
     */
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getComprehensiveDashboard() {
        log.info("Fetching comprehensive analytics dashboard");
        Map<String, Object> dashboard = analyticsService.getComprehensiveDashboard();
        return ResponseEntity.ok(ApiResponse.ok(dashboard, "Analytics dashboard generated"));
    }
}
