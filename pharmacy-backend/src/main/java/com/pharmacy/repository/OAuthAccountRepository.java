package com.pharmacy.repository;

import com.pharmacy.entity.OAuthAccount;
import com.pharmacy.entity.OAuthProvider;
import com.pharmacy.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for OAuthAccount persistence operations.
 */
@Repository
public interface OAuthAccountRepository extends JpaRepository<OAuthAccount, Long> {

    /**
     * Find an OAuth account by provider and provider user ID.
     *
     * @param provider the OAuth provider
     * @param providerUserId the provider-specific user ID
     * @return Optional containing the OAuth account if found
     */
    Optional<OAuthAccount> findByProviderAndProviderUserId(OAuthProvider provider, String providerUserId);

    /**
     * Find all active OAuth accounts linked to a user.
     *
     * @param user the user
     * @return list of active OAuth accounts for this user
     */
    List<OAuthAccount> findByUserAndActiveTrue(User user);

    /**
     * Find all OAuth accounts for a user.
     *
     * @param user the user
     * @return list of OAuth accounts
     */
    List<OAuthAccount> findByUser(User user);

    /**
     * Check if a user has an active OAuth account for a given provider.
     *
     * @param user the user
     * @param provider the OAuth provider
     * @return true if an active OAuth account exists
     */
    boolean existsByUserAndProviderAndActiveTrue(User user, OAuthProvider provider);

    /**
     * Find the most recently used OAuth account for a user.
     *
     * @param user the user
     * @return Optional containing the most recently used OAuth account
     */
    Optional<OAuthAccount> findFirstByUserOrderByLastLoginDesc(User user);
}
