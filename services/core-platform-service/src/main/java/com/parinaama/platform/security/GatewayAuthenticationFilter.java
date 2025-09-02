package com.parinaama.platform.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Gateway Authentication Filter for Core Platform Service
 * Validates requests coming from API Gateway and sets up Spring Security context
 * based on gateway authentication headers.
 */
@Slf4j
@Component
public class GatewayAuthenticationFilter extends OncePerRequestFilter {
    
    private static final String GATEWAY_USER_ID_HEADER = "X-User-Id";
    private static final String GATEWAY_USERNAME_HEADER = "X-Username";
    private static final String GATEWAY_USER_ROLES_HEADER = "X-User-Roles";
    private static final String GATEWAY_TENANT_ID_HEADER = "X-Tenant-Id";

    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                  HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        String requestPath = request.getRequestURI();
        log.debug("Processing gateway authentication for path: {}", requestPath);

        // Skip authentication for public endpoints
        if (isPublicEndpoint(requestPath)) {
            log.debug("Skipping gateway authentication for public endpoint: {}", requestPath);
            filterChain.doFilter(request, response);
            return;
        }

        // Check for gateway authentication headers
        String userId = request.getHeader(GATEWAY_USER_ID_HEADER);
        String username = request.getHeader(GATEWAY_USERNAME_HEADER);
        String userRoles = request.getHeader(GATEWAY_USER_ROLES_HEADER);

        if (userId != null && username != null) {
            log.debug("Found gateway authentication headers for user: {}", username);
            
            try {
                // Parse roles
                List<SimpleGrantedAuthority> authorities = Arrays.stream(
                    userRoles != null ? userRoles.split(",") : new String[]{}
                )
                .filter(role -> !role.trim().isEmpty())
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.trim()))
                .collect(Collectors.toList());

                // Add default authority if no roles specified
                if (authorities.isEmpty()) {
                    authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
                }

                // Create authentication token
                UsernamePasswordAuthenticationToken authentication = 
                    new UsernamePasswordAuthenticationToken(username, null, authorities);
                
                // Add user details
                authentication.setDetails(new GatewayUserDetails(
                    userId, username, userRoles, request.getHeader(GATEWAY_TENANT_ID_HEADER)
                ));

                // Set authentication in security context
                SecurityContextHolder.getContext().setAuthentication(authentication);
                
                log.debug("Successfully authenticated user: {} from gateway headers", username);
                
            } catch (Exception e) {
                log.error("Error processing gateway authentication headers for user: {}", username, e);
                SecurityContextHolder.clearContext();
            }
        } else {
            log.warn("Missing gateway authentication headers for secured endpoint: {}", requestPath);
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Check if the endpoint is public and doesn't require authentication
     */
    private boolean isPublicEndpoint(String path) {
        return path.startsWith("/actuator/health") ||
               path.startsWith("/actuator/info") ||
               path.startsWith("/swagger-ui") ||
               path.startsWith("/api-docs") ||
               path.startsWith("/webjars") ||
               path.endsWith(".html") ||
               path.endsWith(".js") ||
               path.endsWith(".css");
    }

    /**
     * Gateway User Details class to store additional user information
     */
    public static class GatewayUserDetails {
        private final String userId;
        private final String username;
        private final String roles;
        private final String tenantId;

        public GatewayUserDetails(String userId, String username, String roles, String tenantId) {
            this.userId = userId;
            this.username = username;
            this.roles = roles;
            this.tenantId = tenantId;
        }

        public String getUserId() { return userId; }
        public String getUsername() { return username; }
        public String getRoles() { return roles; }
        public String getTenantId() { return tenantId; }
    }
}