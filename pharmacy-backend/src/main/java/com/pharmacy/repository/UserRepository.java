package com.pharmacy.repository;

import com.pharmacy.entity.User;
import com.pharmacy.entity.UserRole;
import com.pharmacy.entity.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByRole(UserRole role);

    List<User> findByActive(Boolean active);

    List<User> findByStatus(UserStatus status);

    @Query("SELECT u FROM User u WHERE u.email LIKE %:searchTerm% OR u.firstname LIKE %:searchTerm%")
    List<User> searchByEmailOrName(@Param("searchTerm") String searchTerm);

    List<User> findByRoleAndActiveTrue(UserRole role);
}
