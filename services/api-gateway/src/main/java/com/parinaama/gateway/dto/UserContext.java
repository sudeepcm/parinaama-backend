package com.parinaama.gateway.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

/**
 * User context extracted from JWT token
 * This information is forwarded to downstream services via headers
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserContext {
    
    private UUID userId;
    private String username;
    private String email;
    private List<String> roles;
    private String tenantId;
    private String sessionId;
    private Long tokenExpiry;
    
    // Enterprise-specific context
    private UUID enterpriseId;
    private String enterpriseName;
    
    // Request tracking
    private String requestId;
    private String clientType; // ADMIN_UI, CONNECT_UI, API
    
    /**
     * Check if user has a specific role
     */
    public boolean hasRole(String role) {
        return roles != null && roles.contains(role);
    }
    
    /**
     * Check if user has any of the specified roles
     */
    public boolean hasAnyRole(String... roles) {
        if (this.roles == null) return false;
        for (String role : roles) {
            if (this.roles.contains(role)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Check if user is an admin
     */
    public boolean isAdmin() {
        return hasRole("ADMIN") || hasRole("SUPER_ADMIN");
    }
    
    /**
     * Check if user belongs to an enterprise
     */
    public boolean hasEnterprise() {
        return enterpriseId != null;
    }
}