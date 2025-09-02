package com.parinaama.identity.controller;

import com.parinaama.common.response.ApiResponse;
import com.parinaama.identity.dto.*;
import com.parinaama.identity.service.AuthenticationService;
import com.parinaama.identity.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication controller for login, logout, registration, and token management
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "Authentication and user registration APIs")
public class AuthController {

    private final AuthenticationService authenticationService;
    private final UserService userService;

    /**
     * User login
     */
    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticate user and return JWT tokens")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        log.info("Login request for username: {}", request.getUsername());
        
        LoginResponse response = authenticationService.login(request);
        return ResponseEntity.ok(
            ApiResponse.success(response, "Login successful")
        );
    }

    /**
     * User registration
     */
    @PostMapping("/register")
    @Operation(summary = "User registration", description = "Register a new user account")
    public ResponseEntity<ApiResponse<UserDto>> register(@Valid @RequestBody RegisterRequest request) {
        log.info("Registration request for username: {}", request.getUsername());
        
        UserDto user = userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(user, "User registered successfully"));
    }

    /**
     * Refresh access token
     */
    @PostMapping("/refresh")
    @Operation(summary = "Refresh token", description = "Refresh access token using refresh token")
    public ResponseEntity<ApiResponse<LoginResponse>> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        log.info("Token refresh request");
        
        LoginResponse response = authenticationService.refreshToken(request);
        return ResponseEntity.ok(
            ApiResponse.success(response, "Token refreshed successfully")
        );
    }

    /**
     * Logout (client-side token invalidation)
     */
    @PostMapping("/logout")
    @Operation(summary = "User logout", description = "Logout user (client should clear tokens)")
    public ResponseEntity<ApiResponse<Void>> logout() {
        log.info("Logout request");
        
        // In a more sophisticated implementation, you might:
        // 1. Add the token to a blacklist
        // 2. Clear server-side sessions
        // 3. Invalidate refresh tokens
        
        return ResponseEntity.ok(
            ApiResponse.<Void>success("Logout successful")
        );
    }

    /**
     * Validate token
     */
    @GetMapping("/validate")
    @Operation(summary = "Validate token", description = "Validate the current JWT token")
    public ResponseEntity<ApiResponse<Boolean>> validateToken() {
        // This endpoint will be protected by JWT filter
        // If the request reaches here, the token is valid
        return ResponseEntity.ok(
            ApiResponse.success(true, "Token is valid")
        );
    }

    /**
     * Check username availability
     */
    @GetMapping("/check-username/{username}")
    @Operation(summary = "Check username availability", description = "Check if username is available for registration")
    public ResponseEntity<ApiResponse<Boolean>> checkUsernameAvailability(@PathVariable String username) {
        boolean available = !userService.getUserByUsername(username).isPresent();
        return ResponseEntity.ok(
            ApiResponse.success(available, available ? "Username is available" : "Username is already taken")
        );
    }

    /**
     * Check email availability
     */
    @GetMapping("/check-email/{email}")
    @Operation(summary = "Check email availability", description = "Check if email is available for registration")
    public ResponseEntity<ApiResponse<Boolean>> checkEmailAvailability(@PathVariable String email) {
        boolean available = !userService.getUserByEmail(email).isPresent();
        return ResponseEntity.ok(
            ApiResponse.success(available, available ? "Email is available" : "Email is already registered")
        );
    }

    /**
     * Reset password
     */
    @PostMapping("/reset-password")
    @Operation(summary = "Reset password", description = "Reset user password using email")
    public ResponseEntity<ApiResponse<Void>> resetPassword(@Valid @RequestBody PasswordResetRequest request) {
        log.info("Password reset request for email: {}", request.getEmail());
        
        authenticationService.resetPassword(request);
        return ResponseEntity.ok(
            ApiResponse.<Void>success("Password reset successful")
        );
    }
    
    /**
     * Create default admin user (for debugging only)
     */
    @PostMapping("/create-admin")
    @Operation(summary = "Create admin user", description = "Create default admin user for testing")
    public ResponseEntity<ApiResponse<UserDto>> createAdminUser() {
        log.info("Creating default admin user");
        
        UserDto adminUser = userService.createAdminUser();
        return ResponseEntity.ok(
            ApiResponse.success(adminUser, "Admin user created successfully")
        );
    }

    /**
     * Fix admin roles (for debugging only)
     */
    @PostMapping("/fix-admin-roles")
    @Operation(summary = "Fix admin roles", description = "Assign missing roles to admin user")
    public ResponseEntity<ApiResponse<UserDto>> fixAdminRoles() {
        log.info("Fixing admin user roles");
        
        UserDto adminUser = userService.fixAdminUserRoles();
        return ResponseEntity.ok(
            ApiResponse.success(adminUser, "Admin user roles fixed successfully")
        );
    }
}