package com.pharmacy.service;

import com.pharmacy.dto.DrugDTO;
import com.pharmacy.dto.request.CreateDrugRequest;
import com.pharmacy.entity.Drug;
import com.pharmacy.entity.DrugCategory;
import com.pharmacy.entity.Supplier;
import com.pharmacy.exception.ResourceNotFoundException;
import com.pharmacy.repository.DrugCategoryRepository;
import com.pharmacy.repository.DrugRepository;
import com.pharmacy.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DrugService {

    private final DrugRepository drugRepository;
    private final DrugCategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;

    @Transactional
    public DrugDTO createDrug(CreateDrugRequest request) {
        log.info("Creating drug: {}", request.getName());

        DrugCategory category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        Supplier supplier = supplierRepository.findById(request.getSupplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));

        Drug drug = Drug.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .category(category)
                .supplier(supplier)
                .expiryDate(request.getExpiryDate())
                .dosage(request.getDosage())
                .manufacturer(request.getManufacturer())
                .build();

        Drug saved = drugRepository.save(drug);
        log.info("Drug created successfully: {}", saved.getId());

        return toDrugDTO(saved);
    }

    public DrugDTO getDrugById(Long id) {
        Drug drug = drugRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Drug not found with id: " + id));
        return toDrugDTO(drug);
    }

    public List<DrugDTO> getAllDrugs() {
        return drugRepository.findAll().stream()
                .map(this::toDrugDTO)
                .collect(Collectors.toList());
    }

    public List<DrugDTO> getDrugsByCategory(Long categoryId) {
        DrugCategory category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        return drugRepository.findByCategory(category).stream()
                .map(this::toDrugDTO)
                .collect(Collectors.toList());
    }

    public List<DrugDTO> searchDrugs(String searchTerm) {
        return drugRepository.searchByNameOrDescription(searchTerm).stream()
                .map(this::toDrugDTO)
                .collect(Collectors.toList());
    }

    public List<DrugDTO> getExpiringDrugs(Integer daysBeforeExpiry) {
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = LocalDate.now().plusDays(daysBeforeExpiry);
        return drugRepository.findDrugsExpiringBetween(startDate, endDate).stream()
                .map(this::toDrugDTO)
                .collect(Collectors.toList());
    }

    public List<DrugDTO> getExpiredDrugs() {
        return drugRepository.findExpiredDrugs().stream()
                .map(this::toDrugDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public DrugDTO updateDrug(Long id, CreateDrugRequest request) {
        log.info("Updating drug: {}", id);

        Drug drug = drugRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Drug not found with id: " + id));

        DrugCategory category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        Supplier supplier = supplierRepository.findById(request.getSupplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));

        drug.setName(request.getName());
        drug.setDescription(request.getDescription());
        drug.setPrice(request.getPrice());
        drug.setCategory(category);
        drug.setSupplier(supplier);
        drug.setExpiryDate(request.getExpiryDate());
        drug.setDosage(request.getDosage());
        drug.setManufacturer(request.getManufacturer());

        Drug updated = drugRepository.save(drug);
        log.info("Drug updated successfully: {}", updated.getId());

        return toDrugDTO(updated);
    }

    @Transactional
    public void deleteDrug(Long id) {
        log.info("Deleting drug: {}", id);
        Drug drug = drugRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Drug not found with id: " + id));
        drugRepository.delete(drug);
        log.info("Drug deleted successfully: {}", id);
    }

    public List<DrugDTO> searchAndFilter(String searchTerm, Long categoryId, 
            Double minPrice, Double maxPrice, String manufacturer) {
        log.info("Searching drugs with filters - term: {}, category: {}, price: {}-{}, manufacturer: {}", 
                searchTerm, categoryId, minPrice, maxPrice, manufacturer);

        List<Drug> drugs = drugRepository.findAll();

        // Apply search term filter
        if (searchTerm != null && !searchTerm.isBlank()) {
            String term = searchTerm.toLowerCase();
            drugs = drugs.stream()
                    .filter(d -> d.getName().toLowerCase().contains(term) || 
                            d.getDescription().toLowerCase().contains(term))
                    .collect(Collectors.toList());
        }

        // Apply category filter
        if (categoryId != null) {
            drugs = drugs.stream()
                    .filter(d -> d.getCategory().getId().equals(categoryId))
                    .collect(Collectors.toList());
        }

        // Apply price range filter
        if (minPrice != null && maxPrice != null) {
            drugs = drugs.stream()
                    .filter(d -> d.getPrice() != null && 
                            d.getPrice().doubleValue() >= minPrice && 
                            d.getPrice().doubleValue() <= maxPrice)
                    .collect(Collectors.toList());
        } else if (minPrice != null) {
            drugs = drugs.stream()
                    .filter(d -> d.getPrice() != null && 
                            d.getPrice().doubleValue() >= minPrice)
                    .collect(Collectors.toList());
        } else if (maxPrice != null) {
            drugs = drugs.stream()
                    .filter(d -> d.getPrice() != null && 
                            d.getPrice().doubleValue() <= maxPrice)
                    .collect(Collectors.toList());
        }

        // Apply manufacturer filter
        if (manufacturer != null && !manufacturer.isBlank()) {
            drugs = drugs.stream()
                    .filter(d -> d.getManufacturer() != null && 
                            d.getManufacturer().equalsIgnoreCase(manufacturer))
                    .collect(Collectors.toList());
        }

        return drugs.stream()
                .map(this::toDrugDTO)
                .collect(Collectors.toList());
    }

    private DrugDTO toDrugDTO(Drug drug) {
        return DrugDTO.builder()
                .id(drug.getId())
                .name(drug.getName())
                .description(drug.getDescription())
                .price(drug.getPrice())
                .categoryId(drug.getCategory().getId())
                .categoryName(drug.getCategory().getName())
                .supplierId(drug.getSupplier().getId())
                .supplierName(drug.getSupplier().getName())
                .expiryDate(drug.getExpiryDate())
                .dosage(drug.getDosage())
                .manufacturer(drug.getManufacturer())
                .active(drug.getActive())
                .createdAt(drug.getCreatedAt())
                .updatedAt(drug.getUpdatedAt())
                .build();
    }
}
