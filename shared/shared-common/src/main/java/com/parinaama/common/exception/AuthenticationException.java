package com.parinaama.common.exception;

import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

/**
 * Authentication related exceptions
 */
public class AuthenticationException extends ParinamaException {

    public AuthenticationException(String errorCode, String message) {
        super(errorCode, message, HttpStatus.UNAUTHORIZED);
    }

    public AuthenticationException(String errorCode, String message, String userMessage) {
        super(errorCode, message, userMessage, HttpStatus.UNAUTHORIZED);
    }

    // Predefined authentication exceptions
    public static class InvalidTokenException extends AuthenticationException {
        public InvalidTokenException(String reason) {
            super("INVALID_TOKEN", 
                  "Invalid token: " + reason,
                  "Your session has expired. Please login again.");
        }
    }

    public static class AccountLockedException extends AuthenticationException {
        public AccountLockedException(String username, LocalDateTime lockedUntil) {
            super("ACCOUNT_LOCKED", 
                  "Account locked: " + username + " until " + lockedUntil,
                  "Your account is temporarily locked due to multiple failed login attempts. Please try again later.");
        }
    }

    public static class AccountDisabledException extends AuthenticationException {
        public AccountDisabledException(String username) {
            super("ACCOUNT_DISABLED", 
                  "Account disabled: " + username,
                  "Your account has been disabled. Please contact support for assistance.");
        }
    }

    public static class TenantMismatchException extends AuthenticationException {
        public TenantMismatchException(String tenantId) {
            super("TENANT_MISMATCH", 
                  "Tenant mismatch: " + tenantId,
                  "Access denied for this organization.");
        }
    }

    public static class UserNotFoundException extends AuthenticationException {
        public UserNotFoundException(String identifier) {
            super("USER_NOT_FOUND", 
                  "User not found: " + identifier,
                  "User account not found.");
        }
    }
}