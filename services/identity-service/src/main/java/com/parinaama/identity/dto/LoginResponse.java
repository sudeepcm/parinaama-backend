package com.parinaama.identity.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Login response DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoginResponse {

    private String accessToken;
    private String refreshToken;
    private String tokenType = "Bearer";
    private Long expiresIn;
    private LocalDateTime expiresAt;
    
    private UserDto user;
    private List<String> roles;
    private List<String> permissions;
    
    private String tenantId;
    private String preferredLanguage;
    
    private Boolean requiresPasswordChange;
    private Boolean requiresEmailVerification;
    private Boolean requiresMobileVerification;
}