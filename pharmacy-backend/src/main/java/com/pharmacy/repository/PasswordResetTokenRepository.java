package com.pharmacy.repository;

import com.pharmacy.entity.PasswordResetToken;
import com.pharmacy.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    @Query("SELECT p FROM PasswordResetToken p WHERE p.token = :token AND p.used = false AND p.expiryDate > CURRENT_TIMESTAMP")
    Optional<PasswordResetToken> findByValidToken(String token);

    @Query("SELECT p FROM PasswordResetToken p WHERE p.token = :token")
    Optional<PasswordResetToken> findByToken(String token);

    @Query("SELECT p FROM PasswordResetToken p WHERE p.user = :user ORDER BY p.createdAt DESC")
    List<PasswordResetToken> findByUser(User user);

    @Modifying
    @Query("DELETE FROM PasswordResetToken p WHERE p.expiryDate <= CURRENT_TIMESTAMP")
    void deleteAllExpired();

    @Modifying
    @Query("DELETE FROM PasswordResetToken p WHERE p.user = :user")
    void deleteAllByUser(User user);

    @Query("SELECT COUNT(p) FROM PasswordResetToken p WHERE p.user = :user AND p.used = false AND p.expiryDate > CURRENT_TIMESTAMP")
    long countValidTokensByUser(User user);
}
