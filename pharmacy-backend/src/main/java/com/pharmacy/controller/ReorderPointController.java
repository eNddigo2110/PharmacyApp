package com.pharmacy.controller;

import com.pharmacy.dto.ReorderPointDTO;
import com.pharmacy.entity.ReorderPoint;
import com.pharmacy.exception.ResourceNotFoundException;
import com.pharmacy.repository.ReorderPointRepository;
import com.pharmacy.repository.DrugRepository;
import com.pharmacy.repository.PharmacyRepository;
import com.pharmacy.repository.SupplierRepository;
import com.pharmacy.entity.Drug;
import com.pharmacy.entity.Pharmacy;
import com.pharmacy.entity.Supplier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST Controller for Reorder Point management
 * Provides endpoints for admins to configure auto-reorder settings
 */
@Slf4j
@RestController
@RequestMapping("/v1/reorder-points")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class ReorderPointController {

    private final ReorderPointRepository reorderPointRepository;
    private final DrugRepository drugRepository;
    private final PharmacyRepository pharmacyRepository;
    private final SupplierRepository supplierRepository;

    /**
     * Get all reorder points
     */
    @GetMapping
    public ResponseEntity<List<ReorderPointDTO>> getAllReorderPoints(
            @RequestParam(required = false) Boolean active) {
        log.info("Getting all reorder points - active: {}", active);

        List<ReorderPoint> reorderPoints;

        if (active != null && active) {
            reorderPoints = reorderPointRepository.findByIsActiveTrue();
        } else {
            reorderPoints = reorderPointRepository.findAll();
        }

        List<ReorderPointDTO> dtos = reorderPoints.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    /**
     * Get reorder point by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ReorderPointDTO> getReorderPointById(@PathVariable Long id) {
        log.info("Getting reorder point: {}", id);

        ReorderPoint reorderPoint = reorderPointRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reorder point not found: " + id));

        return ResponseEntity.ok(convertToDTO(reorderPoint));
    }

    /**
     * Get reorder points for a drug
     */
    @GetMapping("/drug/{drugId}")
    public ResponseEntity<List<ReorderPointDTO>> getReorderPointsForDrug(@PathVariable Long drugId) {
        log.info("Getting reorder points for drug: {}", drugId);

        drugRepository.findById(drugId)
                .orElseThrow(() -> new ResourceNotFoundException("Drug not found: " + drugId));

        List<ReorderPoint> reorderPoints = reorderPointRepository.findByDrugId(drugId);

        List<ReorderPointDTO> dtos = reorderPoints.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    /**
     * Get reorder points for a pharmacy
     */
    @GetMapping("/pharmacy/{pharmacyId}")
    public ResponseEntity<List<ReorderPointDTO>> getReorderPointsForPharmacy(@PathVariable Long pharmacyId) {
        log.info("Getting reorder points for pharmacy: {}", pharmacyId);

        pharmacyRepository.findById(pharmacyId)
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy not found: " + pharmacyId));

        List<ReorderPoint> reorderPoints = reorderPointRepository.findByPharmacyId(pharmacyId);

        List<ReorderPointDTO> dtos = reorderPoints.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    /**
     * Get reorder point for specific pharmacy-drug-supplier combination
     */
    @GetMapping("/pharmacy/{pharmacyId}/drug/{drugId}/supplier/{supplierId}")
    public ResponseEntity<ReorderPointDTO> getReorderPoint(
            @PathVariable Long pharmacyId,
            @PathVariable Long drugId,
            @PathVariable Long supplierId) {
        log.info("Getting reorder point for pharmacy: {}, drug: {}, supplier: {}",
                pharmacyId, drugId, supplierId);

        ReorderPoint reorderPoint = reorderPointRepository
                .findByPharmacyIdAndDrugIdAndSupplierId(pharmacyId, drugId, supplierId)
                .orElseThrow(() -> new ResourceNotFoundException("Reorder point not found"));

        return ResponseEntity.ok(convertToDTO(reorderPoint));
    }

    /**
     * Create new reorder point
     */
    @PostMapping
    public ResponseEntity<ReorderPointDTO> createReorderPoint(@RequestBody ReorderPointDTO dto) {
        log.info("Creating new reorder point for pharmacy: {}, drug: {}, supplier: {}",
                dto.getPharmacyId(), dto.getDrugId(), dto.getSupplierId());

        // Check if already exists
        boolean exists = reorderPointRepository.existsByPharmacyIdAndDrugIdAndSupplierId(
                dto.getPharmacyId(),
                dto.getDrugId(),
                dto.getSupplierId()
        );

        if (exists) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(null);
        }

        Pharmacy pharmacy = pharmacyRepository.findById(dto.getPharmacyId())
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy not found"));
        Drug drug = drugRepository.findById(dto.getDrugId())
                .orElseThrow(() -> new ResourceNotFoundException("Drug not found"));
        Supplier supplier = supplierRepository.findById(dto.getSupplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));

        ReorderPoint reorderPoint = ReorderPoint.builder()
                .pharmacy(pharmacy)
                .drug(drug)
                .supplier(supplier)
                .reorderQuantity(dto.getReorderQuantity())
                .preferredOrderQuantity(dto.getPreferredOrderQuantity())
                .leadTimeDays(dto.getLeadTimeDays() != null ? dto.getLeadTimeDays() : 3)
                .isActive(dto.getIsActive() != null ? dto.getIsActive() : true)
                .build();

        ReorderPoint saved = reorderPointRepository.save(reorderPoint);
        log.info("Reorder point created with ID: {}", saved.getId());

        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(saved));
    }

    /**
     * Update reorder point
     */
    @PutMapping("/{id}")
    public ResponseEntity<ReorderPointDTO> updateReorderPoint(
            @PathVariable Long id,
            @RequestBody ReorderPointDTO updateDTO) {
        log.info("Updating reorder point: {}", id);

        ReorderPoint reorderPoint = reorderPointRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reorder point not found: " + id));

        if (updateDTO.getReorderQuantity() != null) {
            reorderPoint.setReorderQuantity(updateDTO.getReorderQuantity());
        }
        if (updateDTO.getPreferredOrderQuantity() != null) {
            reorderPoint.setPreferredOrderQuantity(updateDTO.getPreferredOrderQuantity());
        }
        if (updateDTO.getLeadTimeDays() != null) {
            reorderPoint.setLeadTimeDays(updateDTO.getLeadTimeDays());
        }
        if (updateDTO.getIsActive() != null) {
            reorderPoint.setIsActive(updateDTO.getIsActive());
        }

        ReorderPoint updated = reorderPointRepository.save(reorderPoint);
        log.info("Reorder point updated: {}", id);

        return ResponseEntity.ok(convertToDTO(updated));
    }

    /**
     * Delete (disable) a reorder point
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReorderPoint(@PathVariable Long id) {
        log.info("Disabling reorder point: {}", id);

        ReorderPoint reorderPoint = reorderPointRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reorder point not found: " + id));

        reorderPoint.setIsActive(false);
        reorderPointRepository.save(reorderPoint);

        return ResponseEntity.noContent().build();
    }

    /**
     * Enable/toggle a reorder point
     */
    @PutMapping("/{id}/toggle")
    public ResponseEntity<ReorderPointDTO> toggleReorderPoint(@PathVariable Long id) {
        log.info("Toggling reorder point: {}", id);

        ReorderPoint reorderPoint = reorderPointRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reorder point not found: " + id));

        reorderPoint.setIsActive(!reorderPoint.getIsActive());
        ReorderPoint updated = reorderPointRepository.save(reorderPoint);

        return ResponseEntity.ok(convertToDTO(updated));
    }

    /**
     * Convert ReorderPoint entity to DTO
     */
    private ReorderPointDTO convertToDTO(ReorderPoint reorderPoint) {
        return ReorderPointDTO.builder()
                .id(reorderPoint.getId())
                .pharmacyId(reorderPoint.getPharmacy().getId())
                .pharmacyName(reorderPoint.getPharmacy().getName())
                .drugId(reorderPoint.getDrug().getId())
                .drugName(reorderPoint.getDrug().getName())
                .supplierId(reorderPoint.getSupplier().getId())
                .supplierName(reorderPoint.getSupplier().getName())
                .reorderQuantity(reorderPoint.getReorderQuantity())
                .preferredOrderQuantity(reorderPoint.getPreferredOrderQuantity())
                .leadTimeDays(reorderPoint.getLeadTimeDays())
                .isActive(reorderPoint.getIsActive())
                .lastAutoOrderDate(reorderPoint.getLastAutoOrderDate())
                .createdAt(reorderPoint.getCreatedAt())
                .updatedAt(reorderPoint.getUpdatedAt())
                .build();
    }
}
