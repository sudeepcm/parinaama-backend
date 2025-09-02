package com.parinaama.entities.registration;

import com.parinaama.entities.base.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * Bank account entity for enterprise registrations
 */
@Entity
@Table(name = "bank_accounts", schema = "core_schema")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class BankAccount extends BaseEntity {

    @Column(name = "service_template_id", nullable = false)
    private String serviceTemplateId;

    @NotBlank
    @Size(max = 100)
    @Column(name = "service_name", nullable = false)
    private String serviceName;

    @NotBlank
    @Size(max = 100)
    @Column(name = "account_holder_name", nullable = false)
    private String accountHolderName;

    @NotBlank
    @Size(max = 30)
    @Column(name = "account_number", nullable = false)
    private String accountNumber;

    @NotBlank
    @Size(max = 11)
    @Column(name = "ifsc_code", nullable = false)
    private String ifscCode;

    @NotBlank
    @Size(max = 100)
    @Column(name = "bank_name", nullable = false)
    private String bankName;

    @Size(max = 100)
    @Column(name = "branch_name")
    private String branchName;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status")
    @Builder.Default
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;

    @Size(max = 500)
    @Column(name = "verification_notes")
    private String verificationNotes;

    @Column(name = "is_primary")
    @Builder.Default
    private Boolean isPrimary = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registration_id")
    private EnterpriseRegistration registration;

    public enum VerificationStatus {
        PENDING,
        VERIFIED,
        FAILED,
        REJECTED
    }

    // Helper methods
    public String getMaskedAccountNumber() {
        if (accountNumber == null || accountNumber.length() < 4) {
            return "****";
        }
        return "**** **** " + accountNumber.substring(accountNumber.length() - 4);
    }
}