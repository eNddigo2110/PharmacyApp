package com.pharmacy.repository;

import com.pharmacy.entity.Pharmacy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PharmacyRepository extends JpaRepository<Pharmacy, Long> {

    Optional<Pharmacy> findByName(String name);

    List<Pharmacy> findByCity(String city);

    List<Pharmacy> findByActive(Boolean active);

    @Query("SELECT p FROM Pharmacy p WHERE p.city = :city AND p.active = true")
    List<Pharmacy> findActivePharmaciesInCity(@Param("city") String city);

    @Query("SELECT p FROM Pharmacy p WHERE p.name LIKE %:searchTerm% OR p.address LIKE %:searchTerm%")
    List<Pharmacy> searchByNameOrAddress(@Param("searchTerm") String searchTerm);

    List<Pharmacy> findByActiveTrue();
}
