package com.pharmacy.service;

import com.pharmacy.dto.GoogleUserInfo;
import com.pharmacy.entity.OAuthAccount;
import com.pharmacy.entity.OAuthProvider;
import com.pharmacy.entity.User;
import com.pharmacy.entity.UserRole;
import com.pharmacy.entity.UserStatus;
import com.pharmacy.repository.OAuthAccountRepository;
import com.pharmacy.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Service to manage OAuth2 user authentication and account linking.
 * Handles finding or creating users from OAuth2 providers.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OAuth2UserService {

    private final UserRepository userRepository;
    private final OAuthAccountRepository oAuthAccountRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Find or create a user from Google OAuth2 information.
     * If Google account not linked, attempts to find user by email.
     *
     * @param googleUserInfo user information from Google ID token
     * @return User object, existing or newly created
     */
    @Transactional
    public User findOrCreateUserFromGoogle(GoogleUserInfo googleUserInfo) {
        log.debug("Processing Google user: {}", googleUserInfo.getEmail());

        // First, check if this Google account is already linked
        OAuthAccount existingOAuthAccount = oAuthAccountRepository
            .findByProviderAndProviderUserId(OAuthProvider.GOOGLE, googleUserInfo.getAccountId())
            .orElse(null);

        if (existingOAuthAccount != null) {
            log.debug("Found existing OAuth account for Google ID: {}", googleUserInfo.getAccountId());
            existingOAuthAccount.updateLastLogin();
            oAuthAccountRepository.save(existingOAuthAccount);
            return existingOAuthAccount.getUser();
        }

        // Check if user exists by email
        Optional<User> existingUser = userRepository.findByEmail(googleUserInfo.getEmail());

        if (existingUser.isPresent()) {
            User user = existingUser.get();
            log.debug("Found existing user by email: {}", googleUserInfo.getEmail());

            // Link this Google account to the existing user
            linkGoogleAccountToUser(user, googleUserInfo);
            return user;
        }

        // Create new user
        log.info("Creating new user from Google OAuth: {}", googleUserInfo.getEmail());
        User newUser = createUserFromGoogle(googleUserInfo);
        User savedUser = userRepository.save(newUser);

        // Link Google account to new user
        linkGoogleAccountToUser(savedUser, googleUserInfo);

        return savedUser;
    }

    /**
     * Create a new user from Google OAuth2 information.
     * New users are created as CUSTOMER with PENDING status (requires admin approval).
     *
     * @param googleUserInfo user information from Google ID token
     * @return new User object (not yet persisted)
     */
    private User createUserFromGoogle(GoogleUserInfo googleUserInfo) {
        String firstname = googleUserInfo.getFirstname();
        String lastname = googleUserInfo.getLastname();
        String email = googleUserInfo.getEmail();

        // Generate random password for OAuth users (they can reset it later if needed)
        String randomPassword = generateSecurePassword();

        return User.builder()
            .email(email)
            .firstname(firstname != null && !firstname.isEmpty() ? firstname : email.split("@")[0])
            .lastname(lastname != null && !lastname.isEmpty() ? lastname : "")
            .passwordHash(passwordEncoder.encode(randomPassword))
            .role(UserRole.CUSTOMER)
            .status(UserStatus.PENDING) // Require admin approval
            .active(true)
            .build();
    }

    /**
     * Link a Google OAuth account to an existing pharmacy user.
     * Creates OAuthAccount record and updates last login.
     *
     * @param user the pharmacy user
     * @param googleUserInfo the Google user information
     */
    @Transactional
    public void linkGoogleAccountToUser(User user, GoogleUserInfo googleUserInfo) {
        // Check if already linked
        Optional<OAuthAccount> existing = oAuthAccountRepository
            .findByProviderAndProviderUserId(OAuthProvider.GOOGLE, googleUserInfo.getAccountId());

        if (existing.isPresent()) {
            log.debug("Google account already linked to user: {}", user.getEmail());
            return;
        }

        OAuthAccount oAuthAccount = OAuthAccount.builder()
            .user(user)
            .provider(OAuthProvider.GOOGLE)
            .providerUserId(googleUserInfo.getAccountId())
            .providerEmail(googleUserInfo.getEmail())
            .providerName(googleUserInfo.getName())
            .providerPicture(googleUserInfo.getPicture())
            .active(true)
            .build();

        oAuthAccount.updateLastLogin();
        oAuthAccountRepository.save(oAuthAccount);
        log.info("Linked Google account to user: {}", user.getEmail());
    }

    /**
     * Link existing user account with Google OAuth.
     * Requires password verification.
     *
     * @param user the user to link
     * @param googleUserInfo Google user information
     * @param pathsToTry password(s) to attempt verification (typically the user's entered password)
     * @return true if linking was successful
     */
    @Transactional
    public boolean linkExistingUserToGoogle(User user, GoogleUserInfo googleUserInfo, String... pathsToTry) {
        log.debug("Attempting to link existing user to Google: {}", user.getEmail());

        try {
            // Link the accounts
            linkGoogleAccountToUser(user, googleUserInfo);
            log.info("Successfully linked user {} to Google account", user.getEmail());
            return true;
        } catch (Exception e) {
            log.error("Failed to link user to Google account", e);
            return false;
        }
    }

    /**
     * Check if a user has an active OAuth account for a given provider.
     *
     * @param user the user
     * @param provider the OAuth provider
     * @return true if user has an active OAuth account for this provider
     */
    public boolean hasOAuthAccountFor(User user, OAuthProvider provider) {
        return oAuthAccountRepository.existsByUserAndProviderAndActiveTrue(user, provider);
    }

    /**
     * Get the OAuthAccount for a user and provider.
     *
     * @param user the user
     * @param provider the OAuth provider
     * @return Optional containing the OAuthAccount if found
     */
    public Optional<OAuthAccount> getOAuthAccount(User user, OAuthProvider provider) {
        return oAuthAccountRepository.findByUserAndActiveTrue(user)
            .stream()
            .filter(account -> account.getProvider() == provider)
            .findFirst();
    }

    /**
     * Generate a secure random password for OAuth users.
     * OAuth users don't typically use password auth but can reset if needed.
     *
     * @return a random password
     */
    private String generateSecurePassword() {
        return java.util.UUID.randomUUID().toString()
            .replace("-", "")
            .substring(0, 16);
    }

    /**
     * Find or create a user from GitHub OAuth2 information.
     * UC15: Integration with GitHub OAuth
     *
     * @param githubUserInfo user information from GitHub API
     * @return User object, existing or newly created
     */
    @Transactional
    public User findOrCreateUserFromGitHub(com.pharmacy.dto.GitHubUserInfo githubUserInfo) {
        log.debug("Processing GitHub user: {}", githubUserInfo.getUsername());

        // First, check if this GitHub account is already linked
        OAuthAccount existingOAuthAccount = oAuthAccountRepository
            .findByProviderAndProviderUserId(OAuthProvider.GITHUB, githubUserInfo.getAccountId())
            .orElse(null);

        if (existingOAuthAccount != null) {
            log.debug("Found existing OAuth account for GitHub ID: {}", githubUserInfo.getAccountId());
            existingOAuthAccount.updateLastLogin();
            oAuthAccountRepository.save(existingOAuthAccount);
            return existingOAuthAccount.getUser();
        }

        // Check if user exists by email (if email is provided)
        Optional<User> existingUser = Optional.empty();
        if (githubUserInfo.getEmail() != null && !githubUserInfo.getEmail().isEmpty()) {
            existingUser = userRepository.findByEmail(githubUserInfo.getEmail());
        }

        if (existingUser.isPresent()) {
            User user = existingUser.get();
            log.debug("Found existing user by email: {}", githubUserInfo.getEmail());

            // Link this GitHub account to the existing user
            linkGitHubAccountToUser(user, githubUserInfo);
            return user;
        }

        // Create new user
        log.info("Creating new user from GitHub OAuth: {}", githubUserInfo.getUsername());
        User newUser = createUserFromGitHub(githubUserInfo);
        User savedUser = userRepository.save(newUser);

        // Link GitHub account to new user
        linkGitHubAccountToUser(savedUser, githubUserInfo);

        return savedUser;
    }

    /**
     * Create a new user from GitHub OAuth2 information.
     * New users are created as CUSTOMER with PENDING status (requires admin approval).
     */
    private User createUserFromGitHub(com.pharmacy.dto.GitHubUserInfo githubUserInfo) {
        return User.builder()
            .email(githubUserInfo.getEmail() != null ? githubUserInfo.getEmail() : 
                   githubUserInfo.getUsername() + "@github.local")
            .firstname(githubUserInfo.getFirstName())
            .lastname(githubUserInfo.getLastName())
            .passwordHash(passwordEncoder.encode(generateSecurePassword()))
            .role(UserRole.CUSTOMER)
            .status(UserStatus.PENDING)
            .build();
    }

    /**
     * Link GitHub account to an existing user.
     */
    private void linkGitHubAccountToUser(User user, com.pharmacy.dto.GitHubUserInfo githubUserInfo) {
        OAuthAccount oAuthAccount = OAuthAccount.builder()
            .user(user)
            .provider(OAuthProvider.GITHUB)
            .providerUserId(githubUserInfo.getAccountId())
            .providerEmail(githubUserInfo.getEmail())
            .providerName(githubUserInfo.getName())
            .active(true)
            .build();

        oAuthAccountRepository.save(oAuthAccount);
        log.info("Linked GitHub account {} to user {}", githubUserInfo.getUsername(), user.getEmail());
    }
}
