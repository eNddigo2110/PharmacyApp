package com.pharmacy.entity;

import lombok.*;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "pharmacy_inventory", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"pharmacy_id", "drug_id"})
}, indexes = {
    @Index(name = "idx_inventory_pharmacy", columnList = "pharmacy_id"),
    @Index(name = "idx_inventory_drug", columnList = "drug_id"),
    @Index(name = "idx_inventory_quantity", columnList = "quantity")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pharmacy_id", nullable = false)
    private Pharmacy pharmacy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "drug_id", nullable = false)
    private Drug drug;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    @Builder.Default
    private Integer minThreshold = 10;

    @Column(nullable = false)
    @Builder.Default
    private Integer maxThreshold = 1000;

    @Column(nullable = false)
    private LocalDateTime lastUpdated;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.lastUpdated = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.lastUpdated = LocalDateTime.now();
    }

    public Boolean isLowStock() {
        return quantity < minThreshold;
    }

    public Boolean isNearExpiry() {
        return false; // Implementation in service layer
    }
}
