package com.pharmacy.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Temporary token store for mock OAuth tokens.
 * Maps mock tokens to user IDs for session management.
 * This is a workaround until real JWT generation is implemented.
 */
@Slf4j
@Component
public class MockTokenStore {
    
    private final ConcurrentMap<String, Long> tokenToUserId = new ConcurrentHashMap<>();
    
    /**
     * Store a mock token and associate it with a user ID
     */
    public void storeToken(String token, Long userId) {
        tokenToUserId.put(token, userId);
        log.debug("Stored mock token for user ID: {}", userId);
    }
    
    /**
     * Get the user ID associated with a mock token
     */
    public Long getUserIdFromToken(String token) {
        return tokenToUserId.get(token);
    }
    
    /**
     * Check if a mock token is valid
     */
    public boolean isValidToken(String token) {
        return tokenToUserId.containsKey(token);
    }
    
    /**
     * Remove a token (logout)
     */
    public void removeToken(String token) {
        tokenToUserId.remove(token);
        log.debug("Removed mock token from store");
    }
    
    /**
     * Clear all tokens
     */
    public void clear() {
        tokenToUserId.clear();
    }
}
