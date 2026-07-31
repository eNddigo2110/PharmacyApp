package com.pharmacy.repository;

import com.pharmacy.entity.Inventory;
import com.pharmacy.entity.Pharmacy;
import com.pharmacy.entity.Drug;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    Optional<Inventory> findByPharmacyAndDrug(Pharmacy pharmacy, Drug drug);

    List<Inventory> findByPharmacy(Pharmacy pharmacy);

    List<Inventory> findByDrug(Drug drug);

    @Query("SELECT i FROM Inventory i WHERE i.quantity < i.minThreshold")
    List<Inventory> findLowStockItems();

    @Query("SELECT i FROM Inventory i WHERE i.quantity > i.maxThreshold")
    List<Inventory> findOverStockItems();

    @Query("SELECT i FROM Inventory i WHERE i.pharmacy.id = :pharmacyId AND i.quantity < i.minThreshold")
    List<Inventory> findLowStockByPharmacy(@Param("pharmacyId") Long pharmacyId);

    @Query("SELECT i FROM Inventory i WHERE i.drug.id = :drugId AND i.quantity > 0")
    List<Inventory> findAvailableLocations(@Param("drugId") Long drugId);

    Optional<Inventory> findByPharmacyIdAndDrugId(Long pharmacyId, Long drugId);
}
