package com.pharmacy.repository;

import com.pharmacy.entity.DrugCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DrugCategoryRepository extends JpaRepository<DrugCategory, Long> {

    Optional<DrugCategory> findByName(String name);

    boolean existsByName(String name);
}
