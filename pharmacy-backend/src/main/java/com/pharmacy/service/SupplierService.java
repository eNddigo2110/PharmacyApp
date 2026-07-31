package com.pharmacy.service;

import com.pharmacy.dto.SupplierDTO;
import com.pharmacy.entity.Supplier;
import com.pharmacy.exception.ResourceNotFoundException;
import com.pharmacy.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SupplierService {

    private final SupplierRepository supplierRepository;

    @Transactional
    public SupplierDTO createSupplier(String name, String email, String phone, String apiEndpoint, String apiKey) {
        log.info("Creating supplier: {}", name);

        Supplier supplier = Supplier.builder()
                .name(name)
                .contactEmail(email)
                .phone(phone)
                .apiEndpoint(apiEndpoint)
                .apiKey(apiKey)
                .build();

        Supplier saved = supplierRepository.save(supplier);
        log.info("Supplier created: {}", saved.getId());

        return toSupplierDTO(saved);
    }

    public SupplierDTO getSupplierById(Long id) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
        return toSupplierDTO(supplier);
    }

    public List<SupplierDTO> getAllSuppliers() {
        return supplierRepository.findAll().stream()
                .map(this::toSupplierDTO)
                .collect(Collectors.toList());
    }

    public List<SupplierDTO> getActiveSuppliers() {
        return supplierRepository.findByActive(true).stream()
                .map(this::toSupplierDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public SupplierDTO updateSupplier(Long id, String name, String email, String phone) {
        log.info("Updating supplier: {}", id);

        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));

        supplier.setName(name);
        supplier.setContactEmail(email);
        supplier.setPhone(phone);

        Supplier updated = supplierRepository.save(supplier);
        log.info("Supplier updated: {}", updated.getId());

        return toSupplierDTO(updated);
    }

    @Transactional
    public void deleteSupplier(Long id) {
        log.info("Deleting supplier: {}", id);
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
        supplierRepository.delete(supplier);
    }

    private SupplierDTO toSupplierDTO(Supplier supplier) {
        return SupplierDTO.builder()
                .id(supplier.getId())
                .name(supplier.getName())
                .contactEmail(supplier.getContactEmail())
                .phone(supplier.getPhone())
                .apiEndpoint(supplier.getApiEndpoint())
                .active(supplier.getActive())
                .createdAt(supplier.getCreatedAt())
                .updatedAt(supplier.getUpdatedAt())
                .build();
    }
}
