package com.pharmacy.service;

import com.pharmacy.dto.DrugCategoryDTO;
import com.pharmacy.entity.DrugCategory;
import com.pharmacy.exception.ResourceNotFoundException;
import com.pharmacy.repository.DrugCategoryRepository;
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
public class DrugCategoryService {

    private final DrugCategoryRepository categoryRepository;

    @Transactional
    public DrugCategoryDTO createCategory(String name, String description) {
        log.info("Creating drug category: {}", name);

        DrugCategory category = DrugCategory.builder()
                .name(name)
                .description(description)
                .build();

        DrugCategory saved = categoryRepository.save(category);
        log.info("Category created: {}", saved.getId());

        return toCategoryDTO(saved);
    }

    public DrugCategoryDTO getCategoryById(Long id) {
        DrugCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        return toCategoryDTO(category);
    }

    public List<DrugCategoryDTO> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(this::toCategoryDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public DrugCategoryDTO updateCategory(Long id, String name, String description) {
        log.info("Updating category: {}", id);

        DrugCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        category.setName(name);
        category.setDescription(description);

        DrugCategory updated = categoryRepository.save(category);
        log.info("Category updated: {}", updated.getId());

        return toCategoryDTO(updated);
    }

    @Transactional
    public void deleteCategory(Long id) {
        log.info("Deleting category: {}", id);
        DrugCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        categoryRepository.delete(category);
    }

    private DrugCategoryDTO toCategoryDTO(DrugCategory category) {
        return DrugCategoryDTO.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }
}
