package com.parinaama.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Business logic related exceptions
 */
public class BusinessException extends ParinamaException {

    public BusinessException(String errorCode, String message) {
        super(errorCode, message, HttpStatus.BAD_REQUEST);
    }

    public BusinessException(String errorCode, String message, String userMessage) {
        super(errorCode, message, userMessage, HttpStatus.BAD_REQUEST);
    }

    public BusinessException(String errorCode, String message, Throwable cause) {
        super(errorCode, message, HttpStatus.BAD_REQUEST, cause);
    }

    // Predefined business exceptions
    public static class InvalidBusinessTemplateException extends BusinessException {
        public InvalidBusinessTemplateException(String templateId) {
            super("INVALID_BUSINESS_TEMPLATE", 
                  "Invalid business template: " + templateId,
                  "The selected business template is not valid or has been discontinued.");
        }
    }

    public static class RegistrationNotFoundException extends BusinessException {
        public RegistrationNotFoundException(String registrationId) {
            super("REGISTRATION_NOT_FOUND", 
                  "Registration not found: " + registrationId,
                  "The registration you're looking for could not be found.");
        }
    }

    public static class DocumentVerificationFailedException extends BusinessException {
        public DocumentVerificationFailedException(String documentId, String reason) {
            super("DOCUMENT_VERIFICATION_FAILED", 
                  "Document verification failed for " + documentId + ": " + reason,
                  "Document verification failed. Please upload a clear, valid document.");
        }
    }

    public static class BankAccountValidationException extends BusinessException {
        public BankAccountValidationException(String accountNumber, String reason) {
            super("BANK_ACCOUNT_VALIDATION_FAILED", 
                  "Bank account validation failed for " + accountNumber + ": " + reason,
                  "Bank account validation failed. Please check your account details.");
        }
    }

    public static class ApprovalWorkflowException extends BusinessException {
        public ApprovalWorkflowException(String registrationId, String currentStatus, String targetStatus) {
            super("INVALID_WORKFLOW_TRANSITION", 
                  String.format("Cannot transition registration %s from %s to %s", registrationId, currentStatus, targetStatus),
                  "This action is not allowed at the current stage of your application.");
        }
    }

    public static class DuplicateRegistrationException extends BusinessException {
        public DuplicateRegistrationException(String identifier, String type) {
            super("DUPLICATE_REGISTRATION", 
                  String.format("Duplicate registration found for %s: %s", type, identifier),
                  "A registration with this information already exists.");
        }
    }

    // Authentication related exceptions moved to AuthenticationException class
    public static class InvalidTokenException extends BusinessException {
        public InvalidTokenException(String reason) {
            super("INVALID_TOKEN", 
                  "Invalid token: " + reason,
                  "Your session has expired. Please login again.");
        }
    }

    public static class AccountLockedException extends BusinessException {
        public AccountLockedException(String username, java.time.LocalDateTime lockedUntil) {
            super("ACCOUNT_LOCKED", 
                  "Account locked: " + username + " until " + lockedUntil,
                  "Your account is temporarily locked due to multiple failed login attempts. Please try again later.");
        }
    }

    public static class AccountDisabledException extends BusinessException {
        public AccountDisabledException(String username) {
            super("ACCOUNT_DISABLED", 
                  "Account disabled: " + username,
                  "Your account has been disabled. Please contact support for assistance.");
        }
    }

    public static class TenantMismatchException extends BusinessException {
        public TenantMismatchException(String tenantId) {
            super("TENANT_MISMATCH", 
                  "Tenant mismatch: " + tenantId,
                  "Access denied for this organization.");
        }
    }

    public static class UserNotFoundException extends BusinessException {
        public UserNotFoundException(String identifier) {
            super("USER_NOT_FOUND", 
                  "User not found: " + identifier,
                  "User account not found.");
        }
    }
}