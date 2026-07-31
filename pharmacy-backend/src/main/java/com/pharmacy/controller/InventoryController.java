package com.pharmacy.controller;

import com.pharmacy.dto.InventoryDTO;
import com.pharmacy.dto.InventoryReportDTO;
import com.pharmacy.dto.InventoryStatusDTO;
import com.pharmacy.dto.request.CreateInventoryRequest;
import com.pharmacy.dto.response.ApiResponse;
import com.pharmacy.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@RestController
@RequestMapping("/v1/inventory")
@RequiredArgsConstructor
@Validated
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping
    public ResponseEntity<ApiResponse<InventoryDTO>> createInventory(
            @Valid @RequestBody CreateInventoryRequest request) {
        InventoryDTO inventory = inventoryService.createInventory(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(inventory, "Inventory created successfully"));
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<InventoryDTO>>> getAllInventory() {
        List<InventoryDTO> inventory = inventoryService.getAllInventory();
        return ResponseEntity.ok(ApiResponse.ok(inventory));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<InventoryDTO>> getInventoryById(@PathVariable Long id) {
        InventoryDTO inventory = inventoryService.getInventoryById(id);
        return ResponseEntity.ok(ApiResponse.ok(inventory));
    }

    @GetMapping("/pharmacy/{pharmacyId}")
    public ResponseEntity<ApiResponse<List<InventoryDTO>>> getInventoryByPharmacy(
            @PathVariable Long pharmacyId) {
        List<InventoryDTO> inventory = inventoryService.getInventoryByPharmacy(pharmacyId);
        return ResponseEntity.ok(ApiResponse.ok(inventory));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse<List<InventoryDTO>>> getLowStockItems() {
        List<InventoryDTO> items = inventoryService.getLowStockItems();
        return ResponseEntity.ok(ApiResponse.ok(items));
    }

    @GetMapping("/pharmacy/{pharmacyId}/low-stock")
    public ResponseEntity<ApiResponse<List<InventoryDTO>>> getLowStockByPharmacy(
            @PathVariable Long pharmacyId) {
        List<InventoryDTO> items = inventoryService.getLowStockByPharmacy(pharmacyId);
        return ResponseEntity.ok(ApiResponse.ok(items));
    }

    @GetMapping("/over-stock")
    public ResponseEntity<ApiResponse<List<InventoryDTO>>> getOverStockItems() {
        List<InventoryDTO> items = inventoryService.getOverStockItems();
        return ResponseEntity.ok(ApiResponse.ok(items));
    }

    @GetMapping("/drug/{drugId}/available")
    public ResponseEntity<ApiResponse<List<InventoryDTO>>> getAvailableLocationsForDrug(
            @PathVariable Long drugId) {
        List<InventoryDTO> locations = inventoryService.getAvailableLocationsForDrug(drugId);
        return ResponseEntity.ok(ApiResponse.ok(locations));
    }

    @PutMapping("/{inventoryId}/quantity")
    public ResponseEntity<ApiResponse<InventoryDTO>> updateQuantity(
            @PathVariable Long inventoryId,
            @RequestParam @NotNull Integer quantity) {
        InventoryDTO inventory = inventoryService.updateQuantity(inventoryId, quantity);
        return ResponseEntity.ok(ApiResponse.ok(inventory, "Quantity updated"));
    }

    @PutMapping("/{inventoryId}")
    public ResponseEntity<ApiResponse<InventoryDTO>> updateInventory(
            @PathVariable Long inventoryId,
            @Valid @RequestBody CreateInventoryRequest request) {
        InventoryDTO inventory = inventoryService.updateInventory(inventoryId, request);
        return ResponseEntity.ok(ApiResponse.ok(inventory, "Inventory updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteInventory(@PathVariable Long id) {
        inventoryService.deleteInventory(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Inventory deleted successfully"));
    }

    @GetMapping("/report/summary")
    public ResponseEntity<ApiResponse<InventoryReportDTO>> getInventoryReport() {
        InventoryReportDTO report = inventoryService.generateReport();
        return ResponseEntity.ok(ApiResponse.ok(report));
    }

    /**
     * Get detailed inventory status with alerts and demand info
     * Used by admin dashboard to track stock and customer orders
     */
    @GetMapping("/status")
    public ResponseEntity<ApiResponse<List<InventoryStatusDTO>>> getInventoryStatus() {
        List<InventoryStatusDTO> status = inventoryService.getInventoryStatus();
        return ResponseEntity.ok(ApiResponse.ok(status));
    }

    @GetMapping("/status/{inventoryId}")
    public ResponseEntity<ApiResponse<InventoryStatusDTO>> getInventoryStatusById(
            @PathVariable Long inventoryId) {
        InventoryStatusDTO status = inventoryService.getInventoryStatusById(inventoryId);
        return ResponseEntity.ok(ApiResponse.ok(status));
    }

    /**
     * Get alert inventory - items with low or no stock
     * Used by admin to prioritize restocking
     */
    @GetMapping("/alerts")
    public ResponseEntity<ApiResponse<List<InventoryStatusDTO>>> getAlertInventory() {
        List<InventoryStatusDTO> alerts = inventoryService.getAlertInventory();
        return ResponseEntity.ok(ApiResponse.ok(alerts));
    }
}
