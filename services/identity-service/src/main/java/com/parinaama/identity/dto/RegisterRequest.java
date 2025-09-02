package com.parinaama.identity.dto;

import com.parinaama.entities.user.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * User registration request DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_.-]+$", message = "Username can only contain letters, numbers, dots, dashes and underscores")
    private String username;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
        message = "Password must contain at least one uppercase letter, one lowercase letter, one number and one special character"
    )
    private String password;

    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
    private String fullName;

    @Pattern(regexp = "^[+]?[1-9]\\d{1,14}$", message = "Please provide a valid mobile number")
    private String mobile;

    @Pattern(regexp = "^[+]?[1-9]\\d{1,14}$", message = "Please provide a valid WhatsApp number")
    private String whatsapp;

    private User.UserType userType = User.UserType.ENTERPRISE;

    private String tenantId;

    @Pattern(regexp = "^(en|hi|ml|ta)$", message = "Preferred language must be one of: en, hi, ml, ta")
    private String preferredLanguage = "en";

    // Terms and conditions
    private Boolean termsAccepted = false;
    private Boolean privacyPolicyAccepted = false;
    private Boolean marketingConsent = false;
}