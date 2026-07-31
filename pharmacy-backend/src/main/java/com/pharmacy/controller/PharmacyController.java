package com.pharmacy.controller;

import com.pharmacy.dto.PharmacyDTO;
import com.pharmacy.dto.request.CreatePharmacyRequest;
import com.pharmacy.dto.response.ApiResponse;
import com.pharmacy.service.PharmacyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

@RestController
@RequestMapping("/v1/pharmacies")
@RequiredArgsConstructor
@Validated
public class PharmacyController {

    private final PharmacyService pharmacyService;

    @PostMapping
    public ResponseEntity<ApiResponse<PharmacyDTO>> createPharmacy(
            @Valid @RequestBody CreatePharmacyRequest request) {
        PharmacyDTO pharmacy = pharmacyService.createPharmacy(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(pharmacy, "Pharmacy created successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PharmacyDTO>> getPharmacyById(@PathVariable Long id) {
        PharmacyDTO pharmacy = pharmacyService.getPharmacyById(id);
        return ResponseEntity.ok(ApiResponse.ok(pharmacy));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PharmacyDTO>>> getAllPharmacies() {
        List<PharmacyDTO> pharmacies = pharmacyService.getAllPharmacies();
        return ResponseEntity.ok(ApiResponse.ok(pharmacies));
    }

    @GetMapping("/city/{city}")
    public ResponseEntity<ApiResponse<List<PharmacyDTO>>> getPharmaciesByCity(@PathVariable String city) {
        List<PharmacyDTO> pharmacies = pharmacyService.getPharmaciesByCity(city);
        return ResponseEntity.ok(ApiResponse.ok(pharmacies));
    }

    @GetMapping("/city/{city}/active")
    public ResponseEntity<ApiResponse<List<PharmacyDTO>>> getActivePharmaciesInCity(
            @PathVariable String city) {
        List<PharmacyDTO> pharmacies = pharmacyService.getActivePharmaciesInCity(city);
        return ResponseEntity.ok(ApiResponse.ok(pharmacies));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<PharmacyDTO>>> searchPharmacies(
            @RequestParam @NotBlank String term) {
        List<PharmacyDTO> pharmacies = pharmacyService.searchPharmacies(term);
        return ResponseEntity.ok(ApiResponse.ok(pharmacies));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PharmacyDTO>> updatePharmacy(
            @PathVariable Long id,
            @Valid @RequestBody CreatePharmacyRequest request) {
        PharmacyDTO pharmacy = pharmacyService.updatePharmacy(id, request);
        return ResponseEntity.ok(ApiResponse.ok(pharmacy, "Pharmacy updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePharmacy(@PathVariable Long id) {
        pharmacyService.deletePharmacy(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Pharmacy deleted successfully"));
    }
}
