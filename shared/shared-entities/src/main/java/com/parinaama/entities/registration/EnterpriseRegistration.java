package com.parinaama.entities.registration;

import com.parinaama.entities.base.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Enterprise registration entity - main entity for the onboarding process
 */
@Entity
@Table(name = "enterprise_registrations", schema = "core_schema")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class EnterpriseRegistration extends BaseEntity {

    @NotBlank
    @Size(max = 50)
    @Column(name = "application_id", unique = true, nullable = false)
    private String applicationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private RegistrationStatus status = RegistrationStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(name = "current_step", nullable = false)
    @Builder.Default
    private RegistrationStep currentStep = RegistrationStep.TEMPLATE;

    @Column(name = "business_template_id", nullable = false)
    private String businessTemplateId;

    @Column(name = "tenant_id")
    private String tenantId;

    // Business Information (JSON stored as text)
    @Column(name = "business_information", columnDefinition = "TEXT")
    private String businessInformationJson;

    @NotBlank
    @Size(max = 200)
    @Column(name = "business_name", nullable = false)
    private String businessName;

    @NotBlank
    @Size(max = 100)
    @Column(name = "contact_person", nullable = false)
    private String contactPerson;

    @NotBlank
    @Size(max = 15)
    @Column(name = "mobile", nullable = false)
    private String mobile;

    @Size(max = 100)
    @Column(name = "email")
    private String email;

    @Size(max = 15)
    @Column(name = "whatsapp")
    private String whatsapp;

    @Size(max = 10)
    @Column(name = "preferred_language")
    @Builder.Default
    private String preferredLanguage = "en";

    // Address information
    @NotBlank
    @Size(max = 500)
    @Column(name = "street_address", nullable = false)
    private String streetAddress;

    @Size(max = 200)
    @Column(name = "landmark")
    private String landmark;

    @NotBlank
    @Size(max = 100)
    @Column(name = "village", nullable = false)
    private String village;

    @NotBlank
    @Size(max = 100)
    @Column(name = "district", nullable = false)
    private String district;

    @NotBlank
    @Size(max = 100)
    @Column(name = "state", nullable = false)
    private String state;

    @NotBlank
    @Size(max = 10)
    @Column(name = "pin_code", nullable = false)
    private String pinCode;

    // Bank accounts
    @OneToMany(mappedBy = "registration", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<BankAccount> bankAccounts = new ArrayList<>();

    // Documents
    @OneToMany(mappedBy = "registration", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<DocumentUpload> documents = new ArrayList<>();

    // Status history
    @OneToMany(mappedBy = "registration", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @OrderBy("createdAt ASC")
    @Builder.Default
    private List<RegistrationStatusHistory> statusHistory = new ArrayList<>();

    // Terms and agreements
    @Column(name = "terms_accepted")
    @Builder.Default
    private Boolean termsAccepted = false;

    @Column(name = "service_agreement_accepted")
    @Builder.Default
    private Boolean serviceAgreementAccepted = false;

    @Column(name = "information_accuracy_confirmed")
    @Builder.Default
    private Boolean informationAccuracyConfirmed = false;

    @Column(name = "communication_consent")
    @Builder.Default
    private Boolean communicationConsent = false;

    // Timestamps
    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "rejected_at")
    private LocalDateTime rejectedAt;

    @Column(name = "last_saved_at")
    private LocalDateTime lastSavedAt;

    // Draft functionality
    @Column(name = "is_draft")
    @Builder.Default
    private Boolean isDraft = true;

    // Approval details
    @Column(name = "approved_by")
    private String approvedBy;

    @Column(name = "rejected_by")
    private String rejectedBy;

    @Size(max = 1000)
    @Column(name = "rejection_reason")
    private String rejectionReason;

    @Size(max = 1000)
    @Column(name = "admin_notes")
    private String adminNotes;

    // Custom field values (JSON)
    @Column(name = "custom_field_values", columnDefinition = "TEXT")
    private String customFieldValuesJson;

    // Completion tracking
    @Column(name = "completion_percentage")
    @Builder.Default
    private Integer completionPercentage = 0;

    public enum RegistrationStatus {
        DRAFT,
        SUBMITTED,
        UNDER_REVIEW,
        BANK_VERIFICATION,
        APPROVED,
        REJECTED,
        CANCELLED
    }

    public enum RegistrationStep {
        TEMPLATE,
        BUSINESS,
        BANK_DOCS,
        REVIEW
    }

    // Helper methods
    public void addBankAccount(BankAccount bankAccount) {
        bankAccounts.add(bankAccount);
        bankAccount.setRegistration(this);
    }

    public void removeBankAccount(BankAccount bankAccount) {
        bankAccounts.remove(bankAccount);
        bankAccount.setRegistration(null);
    }

    public void addDocument(DocumentUpload document) {
        documents.add(document);
        document.setRegistration(this);
    }

    public void removeDocument(DocumentUpload document) {
        documents.remove(document);
        document.setRegistration(null);
    }

    public void addStatusHistory(RegistrationStatus newStatus, String changedBy, String description) {
        RegistrationStatusHistory history = RegistrationStatusHistory.builder()
                .registration(this)
                .fromStatus(this.status)
                .toStatus(newStatus)
                .changedBy(changedBy)
                .description(description)
                .build();
        statusHistory.add(history);
        this.status = newStatus;
    }

    public boolean canTransitionTo(RegistrationStatus newStatus) {
        switch (this.status) {
            case DRAFT:
                return newStatus == RegistrationStatus.SUBMITTED || newStatus == RegistrationStatus.CANCELLED;
            case SUBMITTED:
                return newStatus == RegistrationStatus.UNDER_REVIEW || newStatus == RegistrationStatus.REJECTED;
            case UNDER_REVIEW:
                return newStatus == RegistrationStatus.BANK_VERIFICATION || 
                       newStatus == RegistrationStatus.APPROVED || 
                       newStatus == RegistrationStatus.REJECTED;
            case BANK_VERIFICATION:
                return newStatus == RegistrationStatus.APPROVED || 
                       newStatus == RegistrationStatus.REJECTED ||
                       newStatus == RegistrationStatus.UNDER_REVIEW;
            case APPROVED:
            case REJECTED:
            case CANCELLED:
                return false; // Terminal states
            default:
                return false;
        }
    }

    public boolean isCompleted() {
        return status == RegistrationStatus.APPROVED;
    }

    public boolean isTerminal() {
        return status == RegistrationStatus.APPROVED || 
               status == RegistrationStatus.REJECTED || 
               status == RegistrationStatus.CANCELLED;
    }

    public String getFullAddress() {
        StringBuilder address = new StringBuilder();
        address.append(streetAddress);
        if (landmark != null && !landmark.trim().isEmpty()) {
            address.append(", ").append(landmark);
        }
        address.append(", ").append(village);
        address.append(", ").append(district);
        address.append(", ").append(state);
        address.append(" - ").append(pinCode);
        return address.toString();
    }
}