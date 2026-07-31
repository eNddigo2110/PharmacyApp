package com.pharmacy.repository;

import com.pharmacy.entity.Drug;
import com.pharmacy.entity.DrugCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DrugRepository extends JpaRepository<Drug, Long> {

    Optional<Drug> findByName(String name);

    List<Drug> findByCategory(DrugCategory category);

    List<Drug> findByActive(Boolean active);

    @Query("SELECT d FROM Drug d WHERE d.expiryDate BETWEEN :startDate AND :endDate")
    List<Drug> findDrugsExpiringBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT d FROM Drug d WHERE d.expiryDate < CURRENT_DATE")
    List<Drug> findExpiredDrugs();

    @Query("SELECT d FROM Drug d WHERE d.name LIKE %:searchTerm% OR d.description LIKE %:searchTerm%")
    List<Drug> searchByNameOrDescription(@Param("searchTerm") String searchTerm);
}
