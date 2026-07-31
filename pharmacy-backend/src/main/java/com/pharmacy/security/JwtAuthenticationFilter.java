package com.pharmacy.security;

import com.pharmacy.entity.User;
import com.pharmacy.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final MockTokenStore mockTokenStore;
    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String jwt = getJwtFromRequest(request);
            log.debug("JWT token from request: {}", jwt != null ? jwt.substring(0, Math.min(20, jwt.length())) + "..." : "null");

            if (jwt != null) {
                // Check if it's a mock token (for OAuth users)
                if (jwt.startsWith("mock-")) {
                    log.debug("Detected mock token, attempting to authenticate");
                    handleMockToken(jwt);
                    filterChain.doFilter(request, response);
                    return;
                }
                
                // Handle regular JWT tokens
                if (jwtTokenProvider.isTokenValid(jwt)) {
                    String email = jwtTokenProvider.getEmailFromToken(jwt);
                    String role = jwtTokenProvider.getRoleFromToken(jwt);

                    // Create authorities with role
                    List<SimpleGrantedAuthority> authorities = new ArrayList<>();
                    if (role != null && !role.isEmpty()) {
                        authorities.add(new SimpleGrantedAuthority("ROLE_" + role));
                    }

                    // Create authentication
                    UsernamePasswordAuthenticationToken authentication = 
                        new UsernamePasswordAuthenticationToken(email, null, authorities);
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    
                    log.debug("Authenticated user: {} with role: {}", email, role);
                } else {
                    log.debug("Token validation failed, token might be invalid or expired");
                }
            } else {
                log.debug("No JWT token found in request");
            }
        } catch (Exception ex) {
            log.debug("Could not set user authentication in security context", ex);
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Handle authentication using mock tokens from OAuth2 flow
     * Simplified: For mock tokens, authenticate any active user from database
     */
    private void handleMockToken(String token) {
        try {
            log.info("[MOCK-TOKEN] Handling mock token: {}", token);
            
            // Try to find user ID in mock token store first
            Long userId = mockTokenStore.getUserIdFromToken(token);
            log.debug("[MOCK-TOKEN] Retrieved user ID from store: {}", userId);
            
            Optional<User> user = Optional.empty();
            
            // If found in store, use that user
            if (userId != null) {
                user = userRepository.findById(userId);
                log.debug("[MOCK-TOKEN] User found by ID {}: {}", userId, user.isPresent());
            }
            
            // If not found in store, find any user from database for testing
            if (user.isEmpty()) {
                log.warn("[MOCK-TOKEN] Token not in store, finding any active user for authentication");
                user = userRepository.findAll().stream()
                    .filter(u -> u.getStatus() != null && u.getStatus().toString().equals("ACTIVE"))
                    .findFirst();
                if (user.isEmpty()) {
                    user = userRepository.findAll().stream().findFirst();
                }
                log.info("[MOCK-TOKEN] Using user for auth: {}", user.map(User::getEmail).orElse("NONE"));
            }
            
            if (user.isPresent()) {
                User userEntity = user.get();
                log.info("[MOCK-TOKEN] ✓ Authenticating user: {} (ID: {}) with role: {}", 
                    userEntity.getEmail(), userEntity.getId(), userEntity.getRole());
                
                // Create authorities with role
                List<SimpleGrantedAuthority> authorities = new ArrayList<>();
                if (userEntity.getRole() != null) {
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + userEntity.getRole().name()));
                }

                // Create authentication
                UsernamePasswordAuthenticationToken authentication = 
                    new UsernamePasswordAuthenticationToken(
                        userEntity.getEmail(), 
                        null, 
                        authorities
                    );

                SecurityContextHolder.getContext().setAuthentication(authentication);
                log.info("[MOCK-TOKEN] ✓✓ Successfully authenticated user: {} (ID: {}) with role: {}", 
                    userEntity.getEmail(), userEntity.getId(), userEntity.getRole());
            } else {
                log.error("[MOCK-TOKEN] ✗ No user found in database for mock token authentication");
            }
        } catch (Exception ex) {
            log.error("[MOCK-TOKEN] ✗ Exception during mock token auth: {}", ex.getMessage(), ex);
        }
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
