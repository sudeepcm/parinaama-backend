package com.parinaama.identity.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.parinaama.entities.user.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * User DTO for API responses
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserDto {

    private UUID id;
    private String username;
    private String email;
    private String fullName;
    private String mobile;
    private String whatsapp;
    private User.UserType userType;
    private User.UserStatus status;
    private String tenantId;
    private String preferredLanguage;
    
    private Boolean emailVerified;
    private Boolean mobileVerified;
    private LocalDateTime lastLoginAt;
    
    private List<String> roles;
    private List<String> permissions;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Exclude sensitive information
    // passwordHash, failedLoginAttempts, accountLockedUntil are not included
}