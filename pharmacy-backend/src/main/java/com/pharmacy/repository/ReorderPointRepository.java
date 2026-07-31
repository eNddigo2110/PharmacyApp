package com.pharmacy.repository;

import com.pharmacy.entity.ReorderPoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for ReorderPoint entity
 * Provides database access methods for reorder configurations
 */
@Repository
public interface ReorderPointRepository extends JpaRepository<ReorderPoint, Long> {

    /**
     * Find reorder point by drug and supplier
     */
    Optional<ReorderPoint> findByDrugIdAndSupplierId(Long drugId, Long supplierId);

    /**
     * Find all active reorder points
     */
    List<ReorderPoint> findByIsActiveTrue();

    /**
     * Find reorder points for a pharmacy
     */
    List<ReorderPoint> findByPharmacyId(Long pharmacyId);

    /**
     * Find reorder points for a pharmacy and drug
     */
    List<ReorderPoint> findByPharmacyIdAndDrugId(Long pharmacyId, Long drugId);

    /**
     * Find active reorder points for a pharmacy
     */
    @Query("SELECT rp FROM ReorderPoint rp WHERE rp.pharmacy.id = :pharmacyId AND rp.isActive = true")
    List<ReorderPoint> findActiveReorderPointsForPharmacy(@Param("pharmacyId") Long pharmacyId);

    /**
     * Find reorder points by drug id
     */
    List<ReorderPoint> findByDrugId(Long drugId);

    /**
     * Find reorder points by supplier id
     */
    List<ReorderPoint> findBySupplierId(Long supplierId);

    /**
     * Check if reorder point exists for (pharmacy, drug, supplier)
     */
    boolean existsByPharmacyIdAndDrugIdAndSupplierId(Long pharmacyId, Long drugId, Long supplierId);

    /**
     * Find reorder point by (pharmacy, drug, supplier)
     */
    Optional<ReorderPoint> findByPharmacyIdAndDrugIdAndSupplierId(
            Long pharmacyId,
            Long drugId,
            Long supplierId
    );
}
