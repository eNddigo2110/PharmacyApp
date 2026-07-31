package com.pharmacy.controller;

import com.pharmacy.dto.DrugDTO;
import com.pharmacy.dto.request.CreateDrugRequest;
import com.pharmacy.dto.response.ApiResponse;
import com.pharmacy.service.DrugService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

@RestController
@RequestMapping("/v1/drugs")
@RequiredArgsConstructor
@Validated
public class DrugController {

    private final DrugService drugService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<ApiResponse<DrugDTO>> createDrug(@Valid @RequestBody CreateDrugRequest request) {
        DrugDTO drug = drugService.createDrug(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(drug, "Drug created successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DrugDTO>> getDrugById(@PathVariable Long id) {
        DrugDTO drug = drugService.getDrugById(id);
        return ResponseEntity.ok(ApiResponse.ok(drug));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<DrugDTO>>> getAllDrugs() {
        List<DrugDTO> drugs = drugService.getAllDrugs();
        return ResponseEntity.ok(ApiResponse.ok(drugs));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<ApiResponse<List<DrugDTO>>> getDrugsByCategory(@PathVariable Long categoryId) {
        List<DrugDTO> drugs = drugService.getDrugsByCategory(categoryId);
        return ResponseEntity.ok(ApiResponse.ok(drugs));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<DrugDTO>>> searchDrugs(
            @RequestParam @NotBlank String term) {
        List<DrugDTO> drugs = drugService.searchDrugs(term);
        return ResponseEntity.ok(ApiResponse.ok(drugs));
    }

    @GetMapping("/filter")
    public ResponseEntity<ApiResponse<List<DrugDTO>>> filterDrugs(
            @RequestParam(required = false) String searchTerm,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String manufacturer) {
        List<DrugDTO> drugs = drugService.searchAndFilter(searchTerm, categoryId, minPrice, maxPrice, manufacturer);
        return ResponseEntity.ok(ApiResponse.ok(drugs));
    }

    @GetMapping("/expiring/{days}")
    public ResponseEntity<ApiResponse<List<DrugDTO>>> getExpiringDrugs(
            @PathVariable Integer days) {
        List<DrugDTO> drugs = drugService.getExpiringDrugs(days);
        return ResponseEntity.ok(ApiResponse.ok(drugs));
    }

    @GetMapping("/expired")
    public ResponseEntity<ApiResponse<List<DrugDTO>>> getExpiredDrugs() {
        List<DrugDTO> drugs = drugService.getExpiredDrugs();
        return ResponseEntity.ok(ApiResponse.ok(drugs));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<ApiResponse<DrugDTO>> updateDrug(
            @PathVariable Long id,
            @Valid @RequestBody CreateDrugRequest request) {
        DrugDTO drug = drugService.updateDrug(id, request);
        return ResponseEntity.ok(ApiResponse.ok(drug, "Drug updated successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteDrug(@PathVariable Long id) {
        drugService.deleteDrug(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Drug deleted successfully"));
    }
}
