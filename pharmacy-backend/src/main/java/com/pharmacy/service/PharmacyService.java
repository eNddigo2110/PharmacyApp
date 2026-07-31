package com.pharmacy.service;

import com.pharmacy.dto.PharmacyDTO;
import com.pharmacy.dto.request.CreatePharmacyRequest;
import com.pharmacy.entity.Pharmacy;
import com.pharmacy.exception.ResourceNotFoundException;
import com.pharmacy.repository.PharmacyRepository;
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
public class PharmacyService {

    private final PharmacyRepository pharmacyRepository;

    @Transactional
    public PharmacyDTO createPharmacy(CreatePharmacyRequest request) {
        log.info("Creating pharmacy: {}", request.getName());

        Pharmacy pharmacy = Pharmacy.builder()
                .name(request.getName())
                .address(request.getAddress())
                .city(request.getCity())
                .phone(request.getPhone())
                .email(request.getEmail())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .build();

        Pharmacy saved = pharmacyRepository.save(pharmacy);
        log.info("Pharmacy created: {}", saved.getId());

        return toPharmacyDTO(saved);
    }

    public PharmacyDTO getPharmacyById(Long id) {
        Pharmacy pharmacy = pharmacyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy not found"));
        return toPharmacyDTO(pharmacy);
    }

    public List<PharmacyDTO> getAllPharmacies() {
        return pharmacyRepository.findAll().stream()
                .map(this::toPharmacyDTO)
                .collect(Collectors.toList());
    }

    public List<PharmacyDTO> getPharmaciesByCity(String city) {
        return pharmacyRepository.findByCity(city).stream()
                .map(this::toPharmacyDTO)
                .collect(Collectors.toList());
    }

    public List<PharmacyDTO> getActivePharmaciesInCity(String city) {
        return pharmacyRepository.findActivePharmaciesInCity(city).stream()
                .map(this::toPharmacyDTO)
                .collect(Collectors.toList());
    }

    public List<PharmacyDTO> searchPharmacies(String searchTerm) {
        return pharmacyRepository.searchByNameOrAddress(searchTerm).stream()
                .map(this::toPharmacyDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public PharmacyDTO updatePharmacy(Long id, CreatePharmacyRequest request) {
        log.info("Updating pharmacy: {}", id);

        Pharmacy pharmacy = pharmacyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy not found"));

        pharmacy.setName(request.getName());
        pharmacy.setAddress(request.getAddress());
        pharmacy.setCity(request.getCity());
        pharmacy.setPhone(request.getPhone());
        pharmacy.setEmail(request.getEmail());
        pharmacy.setLatitude(request.getLatitude());
        pharmacy.setLongitude(request.getLongitude());

        Pharmacy updated = pharmacyRepository.save(pharmacy);
        log.info("Pharmacy updated: {}", updated.getId());

        return toPharmacyDTO(updated);
    }

    @Transactional
    public void deletePharmacy(Long id) {
        log.info("Deleting pharmacy: {}", id);
        Pharmacy pharmacy = pharmacyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy not found"));
        pharmacyRepository.delete(pharmacy);
    }

    private PharmacyDTO toPharmacyDTO(Pharmacy pharmacy) {
        return PharmacyDTO.builder()
                .id(pharmacy.getId())
                .name(pharmacy.getName())
                .address(pharmacy.getAddress())
                .city(pharmacy.getCity())
                .phone(pharmacy.getPhone())
                .email(pharmacy.getEmail())
                .latitude(pharmacy.getLatitude())
                .longitude(pharmacy.getLongitude())
                .active(pharmacy.getActive())
                .createdAt(pharmacy.getCreatedAt())
                .updatedAt(pharmacy.getUpdatedAt())
                .build();
    }
}
