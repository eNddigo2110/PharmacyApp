package com.pharmacy.controller;

import com.pharmacy.dto.SupplierDTO;
import com.pharmacy.dto.request.CreateSupplierRequest;
import com.pharmacy.dto.response.ApiResponse;
import com.pharmacy.service.SupplierService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * REST Controller for Supplier management
 * Provides endpoints for admin users to manage suppliers
 * UC11: Управление поставщиками
 */
@Slf4j
@RestController
@RequestMapping("/v1/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;

    /**
     * Get all suppliers
     * PUBLIC - visible to authenticated users
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<SupplierDTO>>> getAllSuppliers() {
        log.info("Getting all suppliers");
        List<SupplierDTO> suppliers = supplierService.getAllSuppliers();
        return ResponseEntity.ok(ApiResponse.ok(suppliers));
    }

    /**
     * Get only active suppliers
     */
    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<SupplierDTO>>> getActiveSuppliers() {
        log.info("Getting active suppliers");
        List<SupplierDTO> suppliers = supplierService.getActiveSuppliers();
        return ResponseEntity.ok(ApiResponse.ok(suppliers));
    }

    /**
     * Get supplier by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SupplierDTO>> getSupplierById(@PathVariable Long id) {
        log.info("Getting supplier by ID: {}", id);
        SupplierDTO supplier = supplierService.getSupplierById(id);
        return ResponseEntity.ok(ApiResponse.ok(supplier));
    }

    /**
     * Create new supplier
     * ADMIN only
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<SupplierDTO>> createSupplier(
            @Valid @RequestBody CreateSupplierRequest request) {
        log.info("Creating supplier: {}", request.getName());
        
        SupplierDTO supplier = supplierService.createSupplier(
                request.getName(),
                request.getEmail(),
                request.getPhone(),
                request.getApiEndpoint(),
                request.getApiKey()
        );
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(supplier, "Supplier created successfully"));
    }

    /**
     * Update supplier
     * ADMIN only
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<SupplierDTO>> updateSupplier(
            @PathVariable Long id,
            @Valid @RequestBody CreateSupplierRequest request) {
        log.info("Updating supplier: {}", id);
        
        SupplierDTO supplier = supplierService.updateSupplier(
                id,
                request.getName(),
                request.getEmail(),
                request.getPhone()
        );
        
        return ResponseEntity.ok(ApiResponse.ok(supplier, "Supplier updated successfully"));
    }

    /**
     * Delete supplier
     * ADMIN only
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteSupplier(@PathVariable Long id) {
        log.info("Deleting supplier: {}", id);
        supplierService.deleteSupplier(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Supplier deleted successfully"));
    }
}
