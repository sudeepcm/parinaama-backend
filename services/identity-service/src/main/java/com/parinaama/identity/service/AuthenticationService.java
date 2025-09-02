package com.parinaama.identity.service;

import com.parinaama.common.exception.BusinessException;
import com.parinaama.common.util.JwtUtil;
import com.parinaama.entities.user.Permission;
import com.parinaama.entities.user.Role;
import com.parinaama.entities.user.User;
import com.parinaama.identity.dto.*;
import com.parinaama.identity.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Authentication service for login, logout, and token management
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final UserService userService;

    @Value("${app.auth.max-failed-attempts:5}")
    private int maxFailedAttempts;

    @Value("${app.auth.lock-duration-minutes:30}")
    private int lockDurationMinutes;

    /**
     * Authenticate user and generate tokens
     */
    @Transactional
    public LoginResponse login(LoginRequest request) {
        log.info("Login attempt for username: {}", request.getUsername());

        User user = userRepository.findByUsernameOrEmail(request.getUsername(), request.getUsername())
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

        // Check if account is locked
        if (!user.isAccountNonLocked()) {
            log.warn("Login attempt on locked account: {}", user.getUsername());
            throw new BusinessException.AccountLockedException(user.getUsername(), user.getAccountLockedUntil());
        }

        // Check if account is enabled
        if (!user.isEnabled()) {
            log.warn("Login attempt on disabled account: {}", user.getUsername());
            throw new BusinessException.AccountDisabledException(user.getUsername());
        }

        // Validate password with comprehensive BCrypt debugging
        log.debug("=== BCrypt Authentication Debug ===");
        log.debug("Login attempt for username: {}", request.getUsername());
        log.debug("Found user: {} with email: {}", user.getUsername(), user.getEmail());
        log.trace("Raw password length: {}", request.getPassword() != null ? request.getPassword().length() : 0);
        log.trace("Stored password hash: {}", user.getPasswordHash());
        log.trace("Password hash length: {}", user.getPasswordHash() != null ? user.getPasswordHash().length() : 0);
        log.trace("Password hash starts with: {}", user.getPasswordHash() != null && user.getPasswordHash().length() > 7 ? user.getPasswordHash().substring(0, 7) : "null");
        
        boolean passwordMatches = passwordEncoder.matches(request.getPassword(), user.getPasswordHash());
        log.debug("BCrypt password validation result: {}", passwordMatches);
        
        if (!passwordMatches) {
            log.warn("Password validation failed for user: {}", user.getUsername());
            log.trace("Raw password for failed validation: '{}'", request.getPassword());
            log.trace("Expected hash format should start with $2a$, $2b$, or $2y$");
            log.trace("Hash format validation: starts with $2? {}", 
                user.getPasswordHash() != null && user.getPasswordHash().startsWith("$2"));
            handleFailedLogin(user);
            throw new BadCredentialsException("Invalid username or password");
        }
        
        log.info("BCrypt password validation successful for user: {}", user.getUsername());

        // Validate tenant if provided
        if (request.getTenantId() != null && !request.getTenantId().equals(user.getTenantId())) {
            log.warn("Tenant mismatch for user: {} - provided: {}, actual: {}", 
                    user.getUsername(), request.getTenantId(), user.getTenantId());
            throw new BusinessException.TenantMismatchException(request.getTenantId());
        }

        // Successful login
        handleSuccessfulLogin(user);

        // Generate tokens
        List<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toList());

        List<String> permissions = user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(Permission::getName)
                .distinct()
                .collect(Collectors.toList());

        String accessToken = jwtUtil.generateAccessToken(
                user.getId().toString(),
                user.getUsername(),
                roles,
                user.getTenantId()
        );

        String refreshToken = jwtUtil.generateRefreshToken(
                user.getId().toString(),
                user.getTenantId()
        );

        UserDto userDto = userService.mapToDto(user);

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(86400L) // 24 hours
                .expiresAt(LocalDateTime.now().plusHours(24))
                .user(userDto)
                .roles(roles)
                .permissions(permissions)
                .tenantId(user.getTenantId())
                .preferredLanguage(user.getPreferredLanguage())
                .requiresPasswordChange(false)
                .requiresEmailVerification(!user.getEmailVerified())
                .requiresMobileVerification(!user.getMobileVerified())
                .build();
    }

    /**
     * Refresh access token using refresh token
     */
    public LoginResponse refreshToken(RefreshTokenRequest request) {
        log.info("Token refresh attempt");

        if (!jwtUtil.validateToken(request.getRefreshToken())) {
            throw new BusinessException.InvalidTokenException("Invalid refresh token");
        }

        String tokenType = jwtUtil.getTokenType(request.getRefreshToken());
        if (!"refresh".equals(tokenType)) {
            throw new BusinessException.InvalidTokenException("Invalid token type");
        }

        String userId = jwtUtil.getUserIdFromToken(request.getRefreshToken());
        String tenantId = jwtUtil.getTenantIdFromToken(request.getRefreshToken());

        User user = userRepository.findById(java.util.UUID.fromString(userId))
                .orElseThrow(() -> new BusinessException.UserNotFoundException(userId));

        if (!user.isEnabled()) {
            throw new BusinessException.AccountDisabledException(user.getUsername());
        }

        // Generate new tokens
        List<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toList());

        List<String> permissions = user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(Permission::getName)
                .distinct()
                .collect(Collectors.toList());

        String accessToken = jwtUtil.generateAccessToken(
                user.getId().toString(),
                user.getUsername(),
                roles,
                user.getTenantId()
        );

        String newRefreshToken = jwtUtil.generateRefreshToken(
                user.getId().toString(),
                user.getTenantId()
        );

        UserDto userDto = userService.mapToDto(user);

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(86400L)
                .expiresAt(LocalDateTime.now().plusHours(24))
                .user(userDto)
                .roles(roles)
                .permissions(permissions)
                .tenantId(user.getTenantId())
                .preferredLanguage(user.getPreferredLanguage())
                .build();
    }

    /**
     * Handle failed login attempt
     */
    private void handleFailedLogin(User user) {
        user.incrementFailedLoginAttempts();
        
        if (user.getFailedLoginAttempts() >= maxFailedAttempts) {
            user.lockAccount(lockDurationMinutes);
            log.warn("Account locked due to too many failed attempts: {}", user.getUsername());
        }
        
        userRepository.save(user);
    }

    /**
     * Handle successful login
     */
    private void handleSuccessfulLogin(User user) {
        user.resetFailedLoginAttempts();
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);
        
        log.info("Successful login for user: {}", user.getUsername());
    }

    /**
     * Reset user password using email
     */
    @Transactional
    public void resetPassword(PasswordResetRequest request) {
        log.info("Password reset request for email: {}", request.getEmail());
        
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BusinessException.UserNotFoundException("User not found with email: " + request.getEmail()));
        
        // Hash the new password with BCrypt debugging
        log.debug("=== BCrypt Password Reset Debug ===");
        log.debug("Resetting password for user: {} with email: {}", user.getUsername(), user.getEmail());
        log.trace("New password length: {}", request.getNewPassword() != null ? request.getNewPassword().length() : 0);
        
        String hashedPassword = passwordEncoder.encode(request.getNewPassword());
        log.trace("Generated new password hash: {}", hashedPassword);
        log.trace("New hash length: {}", hashedPassword.length());
        log.trace("New hash starts with: {}", hashedPassword.substring(0, 7));
        
        user.setPasswordHash(hashedPassword);
        log.debug("Password hash updated for user: {}", user.getUsername());
        
        // Reset failed login attempts
        user.resetFailedLoginAttempts();
        
        // Update the user
        userRepository.save(user);
        
        log.info("Password reset successful for user: {}", user.getUsername());
    }
}