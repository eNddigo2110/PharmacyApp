package com.pharmacy.service;

import com.pharmacy.dto.InventoryDTO;
import com.pharmacy.dto.InventoryReportDTO;
import com.pharmacy.dto.request.CreateInventoryRequest;
import com.pharmacy.entity.*;
import com.pharmacy.exception.ResourceNotFoundException;
import com.pharmacy.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final PharmacyRepository pharmacyRepository;
    private final DrugRepository drugRepository;
    private final OrderItemRepository orderItemRepository;

    @Transactional
    public InventoryDTO createInventory(CreateInventoryRequest request) {
        log.info("Creating inventory entry for pharmacy {} and drug {}", 
                request.getPharmacyId(), request.getDrugId());

        Pharmacy pharmacy = pharmacyRepository.findById(request.getPharmacyId())
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy not found"));

        Drug drug = drugRepository.findById(request.getDrugId())
                .orElseThrow(() -> new ResourceNotFoundException("Drug not found"));

        Inventory inventory = Inventory.builder()
                .pharmacy(pharmacy)
                .drug(drug)
                .quantity(request.getQuantity())
                .minThreshold(request.getMinThreshold())
                .maxThreshold(request.getMaxThreshold())
                .lastUpdated(LocalDateTime.now())
                .build();

        Inventory saved = inventoryRepository.save(inventory);
        log.info("Inventory created: {}", saved.getId());

        return toInventoryDTO(saved);
    }

    public InventoryDTO getInventoryById(Long id) {
        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found"));
        return toInventoryDTO(inventory);
    }

    public List<InventoryDTO> getInventoryByPharmacy(Long pharmacyId) {
        Pharmacy pharmacy = pharmacyRepository.findById(pharmacyId)
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy not found"));
        return inventoryRepository.findByPharmacy(pharmacy).stream()
                .map(this::toInventoryDTO)
                .collect(Collectors.toList());
    }

    public List<InventoryDTO> getAllInventory() {
        log.info("Fetching all inventory items");
        return inventoryRepository.findAll().stream()
                .map(this::toInventoryDTO)
                .collect(Collectors.toList());
    }

    public List<InventoryDTO> getLowStockItems() {
        log.info("Fetching low stock items");
        return inventoryRepository.findLowStockItems().stream()
                .map(this::toInventoryDTO)
                .collect(Collectors.toList());
    }

    public List<InventoryDTO> getLowStockByPharmacy(Long pharmacyId) {
        log.info("Fetching low stock items for pharmacy {}", pharmacyId);
        return inventoryRepository.findLowStockByPharmacy(pharmacyId).stream()
                .map(this::toInventoryDTO)
                .collect(Collectors.toList());
    }

    public List<InventoryDTO> getOverStockItems() {
        return inventoryRepository.findOverStockItems().stream()
                .map(this::toInventoryDTO)
                .collect(Collectors.toList());
    }

    public List<InventoryDTO> getAvailableLocationsForDrug(Long drugId) {
        log.info("Finding available locations for drug {}", drugId);
        return inventoryRepository.findAvailableLocations(drugId).stream()
                .map(this::toInventoryDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public InventoryDTO updateQuantity(Long inventoryId, Integer newQuantity) {
        log.info("Updating inventory {} quantity to {}", inventoryId, newQuantity);

        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found"));

        inventory.setQuantity(newQuantity);
        inventory.setLastUpdated(LocalDateTime.now());

        Inventory updated = inventoryRepository.save(inventory);
        log.info("Inventory quantity updated: {}", inventoryId);

        return toInventoryDTO(updated);
    }

    @Transactional
    public InventoryDTO updateInventory(Long inventoryId, CreateInventoryRequest request) {
        log.info("Updating full inventory entry: {}", inventoryId);

        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found"));

        if (request.getQuantity() != null) {
            inventory.setQuantity(request.getQuantity());
        }
        if (request.getMinThreshold() != null) {
            inventory.setMinThreshold(request.getMinThreshold());
        }
        if (request.getMaxThreshold() != null) {
            inventory.setMaxThreshold(request.getMaxThreshold());
        }
        inventory.setLastUpdated(LocalDateTime.now());

        Inventory updated = inventoryRepository.save(inventory);
        log.info("Inventory updated successfully: {}", inventoryId);

        return toInventoryDTO(updated);
    }

    @Transactional
    public void deleteInventory(Long id) {
        log.info("Deleting inventory: {}", id);
        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found"));
        inventoryRepository.delete(inventory);
    }

    public InventoryReportDTO generateReport() {
        log.info("Generating inventory report");
        
        List<Inventory> allInventory = inventoryRepository.findAll();
        
        long totalItems = allInventory.size();
        long lowStockCount = allInventory.stream().filter(Inventory::isLowStock).count();
        long overStockCount = allInventory.stream()
                .filter(i -> i.getQuantity() > i.getMaxThreshold()).count();
        long normalStockCount = totalItems - lowStockCount - overStockCount;
        
        Double totalInventoryValue = allInventory.stream()
                .mapToDouble(i -> i.getQuantity() * 
                        (i.getDrug().getPrice() != null ? i.getDrug().getPrice().doubleValue() : 0.0))
                .sum();
        
        Integer totalQuantity = allInventory.stream()
                .mapToInt(Inventory::getQuantity)
                .sum();
        
        double averageQuantity = allInventory.isEmpty() ? 0 : 
                (double) totalQuantity / allInventory.size();
        
        long pharmaciesCount = allInventory.stream()
                .map(i -> i.getPharmacy().getId())
                .distinct()
                .count();
        
        long drugsCount = allInventory.stream()
                .map(i -> i.getDrug().getId())
                .distinct()
                .count();
        
        Integer maxQuantity = allInventory.stream()
                .mapToInt(Inventory::getQuantity)
                .max()
                .orElse(0);
        
        Integer minQuantity = allInventory.stream()
                .mapToInt(Inventory::getQuantity)
                .min()
                .orElse(0);

        return InventoryReportDTO.builder()
                .totalItems(totalItems)
                .lowStockCount(lowStockCount)
                .overStockCount(overStockCount)
                .normalStockCount(normalStockCount)
                .totalInventoryValue(totalInventoryValue)
                .totalQuantity(totalQuantity)
                .averageQuantity((int) averageQuantity)
                .pharmaciesCount(pharmaciesCount)
                .drugsCount(drugsCount)
                .maxQuantity(maxQuantity)
                .minQuantity(minQuantity)
                .build();
    }

    private InventoryDTO toInventoryDTO(Inventory inventory) {
        Double price = inventory.getDrug().getPrice() != null 
            ? inventory.getDrug().getPrice().doubleValue() 
            : 0.0;
            
        return InventoryDTO.builder()
                .id(inventory.getId())
                .pharmacyId(inventory.getPharmacy().getId())
                .pharmacyName(inventory.getPharmacy().getName())
                .pharmacyCity(inventory.getPharmacy().getCity())
                .pharmacyAddress(inventory.getPharmacy().getAddress())
                .pharmacyPhone(inventory.getPharmacy().getPhone())
                .drugId(inventory.getDrug().getId())
                .drugName(inventory.getDrug().getName())
                .drugDescription(inventory.getDrug().getDescription())
                .drugPrice(price)
                .quantity(inventory.getQuantity())
                .minThreshold(inventory.getMinThreshold())
                .maxThreshold(inventory.getMaxThreshold())
                .isLowStock(inventory.isLowStock())
                .lastUpdated(inventory.getLastUpdated())
                .createdAt(inventory.getCreatedAt())
                .build();
    }

    /**
     * Get detailed inventory status including alerts and demand info
     * Used for admin dashboard to track stock and customer orders
     */
    public List<com.pharmacy.dto.InventoryStatusDTO> getInventoryStatus() {
        log.info("Fetching inventory status with order analysis");
        
        return inventoryRepository.findAll().stream()
                .map(this::buildInventoryStatus)
                .collect(Collectors.toList());
    }

    /**
     * Get inventory status for a specific inventory record
     */
    public com.pharmacy.dto.InventoryStatusDTO getInventoryStatusById(Long inventoryId) {
        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found"));
        return buildInventoryStatus(inventory);
    }

    /**
     * Get alert inventory items (low stock or out of stock)
     */
    public List<com.pharmacy.dto.InventoryStatusDTO> getAlertInventory() {
        log.info("Fetching alert inventory items");
        
        return inventoryRepository.findAll().stream()
                .map(this::buildInventoryStatus)
                .filter(status -> Boolean.TRUE.equals(status.getIsLowStock()) || 
                                 Boolean.TRUE.equals(status.getIsOutOfStock()))
                .collect(Collectors.toList());
    }

    /**
     * Build detailed inventory status DTO with demand and alert information
     */
    private com.pharmacy.dto.InventoryStatusDTO buildInventoryStatus(Inventory inventory) {
        boolean isLowStock = inventory.isLowStock();
        boolean isOutOfStock = inventory.getQuantity() <= 0;
        boolean isOverstock = inventory.getQuantity() >= inventory.getMaxThreshold();
        
        String stockStatus = isOutOfStock ? "CRITICAL" : 
                             isLowStock ? "LOW" : 
                             isOverstock ? "HIGH" : "NORMAL";
        
        // Count recent orders (last 7 days)
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        Integer recentOrderCount = (int) orderItemRepository.findByDrug(inventory.getDrug())
                .stream()
                .filter(item -> item.getCreatedAt().isAfter(sevenDaysAgo))
                .count();
        
        String recommendation = generateRecommendation(inventory, stockStatus, recentOrderCount);
        
        return com.pharmacy.dto.InventoryStatusDTO.builder()
                .inventoryId(inventory.getId())
                .drugId(inventory.getDrug().getId())
                .drugName(inventory.getDrug().getName())
                .pharmacyId(inventory.getPharmacy().getId())
                .pharmacyName(inventory.getPharmacy().getName())
                .pharmacyCity(inventory.getPharmacy().getCity())
                .currentQuantity(inventory.getQuantity())
                .minThreshold(inventory.getMinThreshold())
                .maxThreshold(inventory.getMaxThreshold())
                .isLowStock(isLowStock)
                .isOutOfStock(isOutOfStock)
                .isOverstock(isOverstock)
                .recentOrderCount(recentOrderCount)
                .stockStatus(stockStatus)
                .recommendation(recommendation)
                .lastUpdated(inventory.getLastUpdated())
                .createdAt(inventory.getCreatedAt())
                .build();
    }

    /**
     * Generate admin recommendation based on stock status
     */
    private String generateRecommendation(Inventory inventory, String stockStatus, int recentOrders) {
        if ("CRITICAL".equals(stockStatus)) {
            int needed = Math.max(inventory.getMaxThreshold(), 
                                inventory.getMinThreshold() * 2);
            return String.format("⛔ URGENTLY REORDER! Need at least %d units. Recent demand: %d orders/week",
                    needed, recentOrders);
        } else if ("LOW".equals(stockStatus)) {
            int needed = Math.max(0, inventory.getMaxThreshold() - inventory.getQuantity());
            return String.format("⚠️ Reorder recommended. Add %d units to reach maximum", needed);
        } else if ("HIGH".equals(stockStatus)) {
            return String.format("ℹ️ Overstock situation. Consider reducing orders or promoting sales");
        } else {
            return String.format("✓ Stock level normal. Recent demand: %d orders/week", recentOrders);
        }
    }
}
