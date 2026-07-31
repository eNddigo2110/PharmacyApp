package com.pharmacy.repository;

import com.pharmacy.entity.SupplierOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for SupplierOrder entity
 * Provides database access methods for supplier orders
 */
@Repository
public interface SupplierOrderRepository extends JpaRepository<SupplierOrder, Long> {

    /**
     * Find orders by status and order type
     */
    List<SupplierOrder> findByStatusAndOrderType(
            SupplierOrder.SupplierOrderStatus status,
            SupplierOrder.OrderType orderType
    );

    /**
     * Find all pending automatic orders
     */
    @Query("SELECT so FROM SupplierOrder so WHERE so.status = 'PENDING' AND so.orderType = 'AUTOMATIC'")
    List<SupplierOrder> findPendingAutoOrders();

    /**
     * Find orders for a pharmacy within a date range
     */
    @Query("SELECT so FROM SupplierOrder so WHERE so.pharmacy.id = :pharmacyId " +
           "AND so.orderDate BETWEEN :startDate AND :endDate " +
           "ORDER BY so.orderDate DESC")
    List<SupplierOrder> findByPharmacyAndDateRange(
            @Param("pharmacyId") Long pharmacyId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    /**
     * Find orders by supplier and status
     */
    List<SupplierOrder> findBySupplierIdAndStatus(Long supplierId, SupplierOrder.SupplierOrderStatus status);

    /**
     * Find recent pending order for same (pharmacy, drug, supplier) to prevent duplicates
     */
    @Query("SELECT so FROM SupplierOrder so WHERE so.pharmacy.id = :pharmacyId " +
           "AND so.drug.id = :drugId AND so.supplier.id = :supplierId " +
           "AND so.status IN ('PENDING', 'CONFIRMED') " +
           "AND so.createdAt > :since " +
           "ORDER BY so.createdAt DESC LIMIT 1")
    Optional<SupplierOrder> findRecentPendingOrder(
            @Param("pharmacyId") Long pharmacyId,
            @Param("drugId") Long drugId,
            @Param("supplierId") Long supplierId,
            @Param("since") LocalDateTime since
    );

    /**
     * Count automatic orders for a pharmacy
     */
    @Query("SELECT COUNT(so) FROM SupplierOrder so WHERE so.pharmacy.id = :pharmacyId " +
           "AND so.orderType = 'AUTOMATIC' AND so.createdAt > :since")
    long countAutoOrdersForPharmacy(
            @Param("pharmacyId") Long pharmacyId,
            @Param("since") LocalDateTime since
    );

    /**
     * Get statistics - sum total price by supplier
     */
    @Query("SELECT so.supplier.name, SUM(so.totalPrice) FROM SupplierOrder so " +
           "WHERE so.status = 'DELIVERED' AND so.createdAt > :since " +
           "GROUP BY so.supplier.id, so.supplier.name")
    List<Object[]> getDeliveredOrdersBySuppplier(@Param("since") LocalDateTime since);

    /**
     * Find orders by pharmacy
     */
    List<SupplierOrder> findByPharmacyId(Long pharmacyId);

    /**
     * Find orders by supplier
     */
    List<SupplierOrder> findBySupplierId(Long supplierId);

    /**
     * Find orders by drug
     */
    List<SupplierOrder> findByDrugId(Long drugId);

    /**
     * Find orders by status
     */
    List<SupplierOrder> findByStatus(SupplierOrder.SupplierOrderStatus status);

    /**
     * Find orders by order type
     */
    List<SupplierOrder> findByOrderType(SupplierOrder.OrderType orderType);
}
