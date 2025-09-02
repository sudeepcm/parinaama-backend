package com.parinaama.entities.servicetemplate;

import com.parinaama.entities.base.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ConsentLetterTemplate entity - Legal consent and agreement templates
 * Supports multi-language, OTP approval system, and variable substitution
 */
@Entity
@Table(name = "consent_letter_templates", schema = "core_schema")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ConsentLetterTemplate extends BaseEntity {

    @NotBlank
    @Size(max = 255)
    @Column(name = "name", nullable = false)
    private String name;

    @Size(max = 1000)
    @Column(name = "description")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "template_type", nullable = false)
    private TemplateType templateType;

    @Size(max = 10)
    @Column(name = "language", nullable = false)
    @Builder.Default
    private String language = "en";

    @Size(max = 20)
    @Column(name = "template_version")
    @Builder.Default
    private String templateVersion = "1.0.0";

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    @Builder.Default
    private TemplateStatus status = TemplateStatus.DRAFT;

    // Template Content - Rich content with variables
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "content", columnDefinition = "jsonb", nullable = false)
    @Builder.Default
    private TemplateContent content = new TemplateContent();

    // Legal Compliance Configuration
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "legal_compliance", columnDefinition = "jsonb")
    @Builder.Default
    private LegalCompliance legalCompliance = new LegalCompliance();

    // Variable Configuration - Available variables for substitution
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "variable_configuration", columnDefinition = "jsonb")
    @Builder.Default
    private VariableConfiguration variableConfiguration = new VariableConfiguration();

    // OTP Approval System (replacing digital signatures)
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "otp_approval_config", columnDefinition = "jsonb")
    @Builder.Default
    private OtpApprovalConfig otpApprovalConfig = new OtpApprovalConfig();

    // Multi-language Support
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "translations", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, TemplateContent> translations = new HashMap<>();

    // Template Usage and Analytics
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "usage_analytics", columnDefinition = "jsonb")
    @Builder.Default
    private UsageAnalytics usageAnalytics = new UsageAnalytics();

    // Template Metadata
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    @Builder.Default
    private TemplateMetadata metadata = new TemplateMetadata();

    // Enums
    public enum TemplateType {
        SERVICE_AGREEMENT,
        TERMS_CONDITIONS,
        PRIVACY_POLICY,
        LIABILITY_WAIVER,
        CONSENT_FORM,
        DATA_PROCESSING,
        PHOTO_CONSENT,
        CUSTOM
    }

    public enum TemplateStatus {
        DRAFT, ACTIVE, INACTIVE, ARCHIVED, PENDING_APPROVAL
    }

    // Inner Classes
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TemplateContent {
        @Builder.Default
        private String title = "";
        
        @Builder.Default
        private String header = "";
        
        @Builder.Default
        private String body = "";
        
        @Builder.Default
        private String footer = "";
        
        @Builder.Default
        private List<String> clauses = new ArrayList<>();
        
        @Builder.Default
        private List<String> variables = new ArrayList<>();
        
        @Builder.Default
        private Map<String, Object> formatting = new HashMap<>();
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LegalCompliance {
        @Builder.Default
        private String jurisdiction = "IN"; // India by default
        
        @Builder.Default
        private List<String> applicableLaws = new ArrayList<>();
        
        @Builder.Default
        private String legalReviewStatus = "pending";
        
        private String reviewedBy;
        private String reviewDate;
        
        @Builder.Default
        private Integer retentionPeriodDays = 2555; // 7 years
        
        @Builder.Default
        private Boolean requiresNotarization = false;
        
        @Builder.Default
        private Boolean requiresWitness = false;
        
        @Builder.Default
        private ComplianceChecks complianceChecks = new ComplianceChecks();

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class ComplianceChecks {
            @Builder.Default
            private Boolean gdprCompliant = false;
            
            @Builder.Default
            private Boolean dataProtectionAct = true;
            
            @Builder.Default
            private Boolean consumerProtectionAct = true;
            
            @Builder.Default
            private Boolean contractsAct = true;
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VariableConfiguration {
        // Customer variables
        @Builder.Default
        private List<String> customerVariables = List.of(
            "customer_name", "customer_phone", "customer_email", 
            "customer_address", "customer_id"
        );
        
        // Enterprise variables  
        @Builder.Default
        private List<String> enterpriseVariables = List.of(
            "enterprise_name", "enterprise_contact", "enterprise_address",
            "enterprise_license", "enterprise_gst"
        );
        
        // Service variables
        @Builder.Default
        private List<String> serviceVariables = List.of(
            "service_name", "service_date", "service_time", 
            "service_amount", "service_duration", "service_address"
        );
        
        // System variables
        @Builder.Default
        private List<String> systemVariables = List.of(
            "current_date", "current_time", "booking_id",
            "platform_name", "platform_support"
        );
        
        // Custom variables (configurable per template)
        @Builder.Default
        private List<CustomVariable> customVariables = new ArrayList<>();

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class CustomVariable {
            private String name;
            private String label;
            private String dataType; // text, number, date, boolean
            private String defaultValue;
            private Boolean required;
            private String description;
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OtpApprovalConfig {
        @Builder.Default
        private Boolean enabled = true;
        
        @Builder.Default
        private OtpMethod otpMethod = OtpMethod.SMS;
        
        @Builder.Default
        private Integer otpValidityMinutes = 10;
        
        @Builder.Default
        private Integer maxAttempts = 3;
        
        @Builder.Default
        private Boolean requiresBothParties = true; // Customer and Enterprise both need to approve
        
        @Builder.Default
        private Boolean enableEmailBackup = true;
        
        @Builder.Default
        private ApprovalWorkflow approvalWorkflow = new ApprovalWorkflow();

        public enum OtpMethod {
            SMS, EMAIL, BOTH
        }

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class ApprovalWorkflow {
            @Builder.Default
            private List<String> approvalSteps = List.of(
                "template_review", "otp_verification", "final_approval"
            );
            
            @Builder.Default
            private Boolean requiresAdminApproval = false;
            
            @Builder.Default
            private Integer approvalTimeoutHours = 24;
            
            @Builder.Default
            private String escalationPolicy = "auto_approve"; // auto_approve, manual_review, reject
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UsageAnalytics {
        @Builder.Default
        private Long totalUsage = 0L;
        
        @Builder.Default
        private Long successfulApprovals = 0L;
        
        @Builder.Default
        private Long failedApprovals = 0L;
        
        @Builder.Default
        private Double approvalRate = 0.0;
        
        private String lastUsed;
        
        @Builder.Default
        private Map<String, Long> usageByService = new HashMap<>();
        
        @Builder.Default
        private Map<String, Long> usageByLanguage = new HashMap<>();
        
        @Builder.Default
        private List<String> commonFailureReasons = new ArrayList<>();
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TemplateMetadata {
        private String createdBy;
        private String lastModifiedBy;
        
        @Builder.Default
        private List<String> tags = new ArrayList<>();
        
        @Builder.Default
        private String category = "general";
        
        @Builder.Default
        private Integer priority = 1; // 1=Low, 2=Medium, 3=High
        
        @Builder.Default
        private Boolean isSystemTemplate = false;
        
        @Builder.Default
        private String visibility = "public"; // public, private, restricted
        
        @Builder.Default
        private List<String> applicableServices = new ArrayList<>();
        
        private String approvalHistory;
    }

    // Helper Methods
    public void addTranslation(String language, TemplateContent content) {
        translations.put(language, content);
    }

    public TemplateContent getTranslation(String language) {
        return translations.getOrDefault(language, content);
    }

    public void addCustomVariable(String name, String label, String dataType, String defaultValue, Boolean required) {
        VariableConfiguration.CustomVariable variable = VariableConfiguration.CustomVariable.builder()
                .name(name)
                .label(label)
                .dataType(dataType != null ? dataType : "text")
                .defaultValue(defaultValue)
                .required(required != null ? required : false)
                .build();
        
        variableConfiguration.getCustomVariables().add(variable);
    }

    public void removeCustomVariable(String name) {
        variableConfiguration.getCustomVariables()
                .removeIf(variable -> variable.getName().equals(name));
    }

    public List<String> getAllAvailableVariables() {
        List<String> allVariables = new ArrayList<>();
        allVariables.addAll(variableConfiguration.getCustomerVariables());
        allVariables.addAll(variableConfiguration.getEnterpriseVariables());
        allVariables.addAll(variableConfiguration.getServiceVariables());
        allVariables.addAll(variableConfiguration.getSystemVariables());
        
        variableConfiguration.getCustomVariables().forEach(cv -> 
            allVariables.add(cv.getName())
        );
        
        return allVariables;
    }

    public boolean isReadyForActivation() {
        return status == TemplateStatus.DRAFT &&
                content != null &&
                !content.getTitle().trim().isEmpty() &&
                !content.getBody().trim().isEmpty() &&
                legalCompliance.getLegalReviewStatus().equals("approved");
    }

    public boolean requiresLegalReview() {
        return templateType == TemplateType.TERMS_CONDITIONS ||
                templateType == TemplateType.LIABILITY_WAIVER ||
                templateType == TemplateType.DATA_PROCESSING ||
                legalCompliance.getRequiresNotarization();
    }

    public void incrementUsage() {
        usageAnalytics.setTotalUsage(usageAnalytics.getTotalUsage() + 1);
        usageAnalytics.setLastUsed(java.time.Instant.now().toString());
    }

    public void recordApproval(boolean successful, String language, String serviceType) {
        if (successful) {
            usageAnalytics.setSuccessfulApprovals(usageAnalytics.getSuccessfulApprovals() + 1);
        } else {
            usageAnalytics.setFailedApprovals(usageAnalytics.getFailedApprovals() + 1);
        }
        
        // Update usage by language
        usageAnalytics.getUsageByLanguage().merge(language, 1L, Long::sum);
        
        // Update usage by service
        if (serviceType != null) {
            usageAnalytics.getUsageByService().merge(serviceType, 1L, Long::sum);
        }
        
        // Recalculate approval rate
        long total = usageAnalytics.getSuccessfulApprovals() + usageAnalytics.getFailedApprovals();
        if (total > 0) {
            usageAnalytics.setApprovalRate(
                (double) usageAnalytics.getSuccessfulApprovals() / total * 100
            );
        }
    }

    public String generatePreview(Map<String, String> variableValues) {
        String preview = content.getBody();
        
        // Replace all available variables
        for (String variable : getAllAvailableVariables()) {
            String placeholder = "{{" + variable + "}}";
            String value = variableValues.getOrDefault(variable, placeholder);
            preview = preview.replace(placeholder, value);
        }
        
        return preview;
    }
}