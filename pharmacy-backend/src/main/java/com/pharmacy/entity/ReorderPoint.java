package com.pharmacy.entity;

import lombok.*;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity for managing reorder points and thresholds
 * Defines when and how much to order for each drug at each pharmacy
 */
@Entity
@Table(name = "reorder_points", indexes = {
    @Index(name = "idx_reorder_point_drug_supplier", columnList = "drug_id, supplier_id"),
    @Index(name = "idx_reorder_point_active", columnList = "is_active"),
    @Index(name = "idx_reorder_point_pharmacy", columnList = "pharmacy_id"),
    @Index(name = "idx_reorder_point_drug", columnList = "drug_id")
}, uniqueConstraints = {
    @UniqueConstraint(columnNames = {"pharmacy_id", "drug_id", "supplier_id"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReorderPoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pharmacy_id", nullable = false)
    private Pharmacy pharmacy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "drug_id", nullable = false)
    private Drug drug;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @Column(nullable = false)
    private Integer reorderQuantity;

    @Column(nullable = false)
    private Integer preferredOrderQuantity;

    @Column(nullable = false)
    @Builder.Default
    private Integer leadTimeDays = 3;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column
    private LocalDateTime lastAutoOrderDate;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Check if enough time has passed since last auto order
     * (Prevents flooding with orders)
     */
    public boolean canAutoOrder() {
        if (lastAutoOrderDate == null) {
            return true;
        }
        // Must wait at least 1 hour between auto orders for same drug
        return lastAutoOrderDate.plusHours(1).isBefore(LocalDateTime.now());
    }
}
