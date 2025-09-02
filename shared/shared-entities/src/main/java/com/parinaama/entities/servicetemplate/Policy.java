package com.parinaama.entities.servicetemplate;

import com.parinaama.entities.base.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Policy entity - Base entity for cancellation and fulfillment policies
 * Supports complex rule configurations matching the UI implementation
 */
@Entity
@Table(name = "policies", schema = "core_schema")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Policy extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = "policy_type", nullable = false)
    private PolicyType type;

    @NotBlank
    @Size(max = 100)
    @Column(name = "name", nullable = false)
    private String name;

    @Size(max = 500)
    @Column(name = "description")
    private String description;

    @Size(max = 20)
    @Column(name = "status")
    @Builder.Default
    private String status = "ACTIVE";

    @Size(max = 20)
    @Column(name = "version")
    @Builder.Default
    private String templateVersion = "1.0.0";

    // Cancellation-specific configuration (stored as JSON for flexibility)
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "cancellation_policy", columnDefinition = "jsonb")
    private CancellationConfig cancellation;

    // Fulfillment-specific configuration (stored as JSON for flexibility)
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "fulfillment_policy", columnDefinition = "jsonb")
    private FulfillmentConfig fulfillment;

    public enum PolicyType {
        CANCELLATION,
        FULFILLMENT
    }

    // Cancellation Policy Configuration
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CancellationConfig {
        @Builder.Default
        private List<CancellationRule> rules = new ArrayList<>();
        @Builder.Default
        private NoShowPolicy noShowPolicy = new NoShowPolicy();
        @Builder.Default
        private List<String> emergencyExceptions = List.of(
            "Medical emergency", "Natural disaster", "Government restrictions", "Family emergency"
        );
        @Builder.Default
        private RefundProcessing refundProcessing = new RefundProcessing();
        private String customTerms;

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class CancellationRule {
            private String id;
            @Builder.Default
            private Integer timeBeforeService = 24; // hours
            @Builder.Default
            private String timeUnit = "hours";
            @Builder.Default
            private Integer refundPercentage = 0;
            @Builder.Default
            private BigDecimal cancellationFee = BigDecimal.ZERO;
            @Builder.Default
            private String applicableFor = "all"; // all, regular, premium, etc.
            private String description;
            @Builder.Default
            private List<String> conditions = new ArrayList<>();
        }

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class NoShowPolicy {
            @Builder.Default
            private Boolean enabled = true;
            @Builder.Default
            private Integer refundPercentage = 0;
            @Builder.Default
            private Boolean rescheduleAllowed = false;
            @Builder.Default
            private BigDecimal penaltyAmount = BigDecimal.ZERO;
        }

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class RefundProcessing {
            @Builder.Default
            private String method = "original_payment_method"; // original_payment_method, bank_transfer, wallet
            @Builder.Default
            private Integer processingDays = 5;
            @Builder.Default
            private BigDecimal minimumRefundAmount = BigDecimal.valueOf(10);
        }
    }

    // Fulfillment Policy Configuration
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FulfillmentConfig {
        @Builder.Default
        private CompletionCriteria completionCriteria = new CompletionCriteria();
        @Builder.Default
        private QualityAssurance qualityAssurance = new QualityAssurance();
        @Builder.Default
        private PaymentRelease paymentRelease = new PaymentRelease();
        @Builder.Default
        private FollowUp followUp = new FollowUp();
        @Builder.Default
        private ServiceStandards serviceStandards = new ServiceStandards();

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class CompletionCriteria {
            @Builder.Default
            private Boolean requiresPhotoProof = false;
            @Builder.Default
            private Boolean requiresCustomerConfirmation = true;
            @Builder.Default
            private Boolean requiresQualityRating = false;
            @Builder.Default
            private Integer minimumRating = 3;
            @Builder.Default
            private Integer autoCompleteAfter = 24; // hours
            @Builder.Default
            private List<CustomCriterion> customCriteria = new ArrayList<>();

            @Data
            @Builder
            @NoArgsConstructor
            @AllArgsConstructor
            public static class CustomCriterion {
                private String id;
                private String description;
                @Builder.Default
                private Boolean required = false;
            }
        }

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class QualityAssurance {
            @Builder.Default
            private Boolean enabled = false;
            @Builder.Default
            private List<QualityCheckItem> checklist = new ArrayList<>();
            @Builder.Default
            private Boolean reviewRequired = false;
            @Builder.Default
            private List<String> escalationRules = new ArrayList<>();
            @Builder.Default
            private List<String> qualityMetrics = new ArrayList<>();

            @Data
            @Builder
            @NoArgsConstructor
            @AllArgsConstructor
            public static class QualityCheckItem {
                private String id;
                private String description;
                @Builder.Default
                private Boolean required = false;
                @Builder.Default
                private String category = "general";
                @Builder.Default
                private Integer weight = 1;
            }
        }

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class PaymentRelease {
            @Builder.Default
            private String releaseCondition = "service_completion";
            @Builder.Default
            private Integer holdPeriod = 0; // hours
            @Builder.Default
            private Integer disputeWindow = 72; // hours
            @Builder.Default
            private Boolean partialReleaseAllowed = false;
        }

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class FollowUp {
            @Builder.Default
            private Boolean enabled = false;
            @Builder.Default
            private Integer timing = 24; // hours after completion
            @Builder.Default
            private String method = "email"; // email, sms, call
            private String template;
            @Builder.Default
            private Integer reminderCount = 2;
        }

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class ServiceStandards {
            @Builder.Default
            private TimelinessSetting timeliness = new TimelinessSetting();
            @Builder.Default
            private CleanlinessSetting cleanliness = new CleanlinessSetting();
            @Builder.Default
            private ProfessionalismSetting professionalism = new ProfessionalismSetting();
            @Builder.Default
            private CommunicationSetting communication = new CommunicationSetting();

            @Data
            @Builder
            @NoArgsConstructor
            @AllArgsConstructor
            public static class TimelinessSetting {
                @Builder.Default
                private Boolean enabled = false;
                @Builder.Default
                private Integer tolerance = 15; // minutes
            }

            @Data
            @Builder
            @NoArgsConstructor
            @AllArgsConstructor
            public static class CleanlinessSetting {
                @Builder.Default
                private Boolean enabled = false;
                @Builder.Default
                private String standardLevel = "basic"; // basic, standard, premium
            }

            @Data
            @Builder
            @NoArgsConstructor
            @AllArgsConstructor
            public static class ProfessionalismSetting {
                @Builder.Default
                private Boolean enabled = false;
                @Builder.Default
                private Boolean dresscode = false;
            }

            @Data
            @Builder
            @NoArgsConstructor
            @AllArgsConstructor
            public static class CommunicationSetting {
                @Builder.Default
                private Boolean enabled = false;
                @Builder.Default
                private String language = "local";
            }
        }
    }

    // Helper methods for cancellation policies
    public void addCancellationRule(Integer hoursBeforeService, Integer refundPercentage, BigDecimal cancellationFee, String description) {
        if (this.type != PolicyType.CANCELLATION) {
            throw new IllegalStateException("Cannot add cancellation rule to non-cancellation policy");
        }
        
        if (this.cancellation == null) {
            this.cancellation = new CancellationConfig();
        }

        CancellationConfig.CancellationRule rule = CancellationConfig.CancellationRule.builder()
                .id("rule_" + System.currentTimeMillis())
                .timeBeforeService(hoursBeforeService)
                .timeUnit("hours")
                .refundPercentage(refundPercentage)
                .cancellationFee(cancellationFee != null ? cancellationFee : BigDecimal.ZERO)
                .applicableFor("all")
                .description(description)
                .build();

        this.cancellation.getRules().add(rule);
    }

    public void removeCancellationRule(String ruleId) {
        if (this.type == PolicyType.CANCELLATION && this.cancellation != null) {
            this.cancellation.getRules().removeIf(rule -> rule.getId().equals(ruleId));
        }
    }

    public CancellationConfig.CancellationRule findApplicableCancellationRule(Integer hoursBeforeService, String customerType) {
        if (this.type != PolicyType.CANCELLATION || this.cancellation == null) {
            return null;
        }

        return this.cancellation.getRules().stream()
                .filter(rule -> hoursBeforeService >= rule.getTimeBeforeService())
                .filter(rule -> "all".equals(rule.getApplicableFor()) || customerType.equals(rule.getApplicableFor()))
                .findFirst()
                .orElse(null);
    }

    // Helper methods for fulfillment policies
    public void addQualityCheckItem(String description, boolean required, String category, int weight) {
        if (this.type != PolicyType.FULFILLMENT) {
            throw new IllegalStateException("Cannot add quality check to non-fulfillment policy");
        }

        if (this.fulfillment == null) {
            this.fulfillment = new FulfillmentConfig();
        }

        FulfillmentConfig.QualityAssurance.QualityCheckItem item = 
            FulfillmentConfig.QualityAssurance.QualityCheckItem.builder()
                .id("check_" + System.currentTimeMillis())
                .description(description)
                .required(required)
                .category(category)
                .weight(weight)
                .build();

        this.fulfillment.getQualityAssurance().getChecklist().add(item);
    }

    // Validation methods
    public boolean isValid() {
        if (name == null || name.trim().isEmpty()) return false;
        if (type == null) return false;

        if (type == PolicyType.CANCELLATION) {
            return validateCancellationPolicy();
        } else if (type == PolicyType.FULFILLMENT) {
            return validateFulfillmentPolicy();
        }

        return false;
    }

    private boolean validateCancellationPolicy() {
        // Allow empty cancellation configuration for basic policies
        if (cancellation == null) return true;
        
        // If cancellation config exists, validate its rules
        if (cancellation.getRules() != null && !cancellation.getRules().isEmpty()) {
            return cancellation.getRules().stream().allMatch(rule ->
                    rule.getRefundPercentage() >= 0 && rule.getRefundPercentage() <= 100 &&
                    rule.getCancellationFee().compareTo(BigDecimal.ZERO) >= 0 &&
                    rule.getTimeBeforeService() >= 0
            );
        }
        
        return true; // Valid even with empty or null rules for basic policies
    }

    private boolean validateFulfillmentPolicy() {
        // Allow empty fulfillment configuration for basic policies
        if (fulfillment == null) return true;

        // If fulfillment config exists, validate its criteria
        if (fulfillment.getCompletionCriteria() != null) {
            FulfillmentConfig.CompletionCriteria criteria = fulfillment.getCompletionCriteria();
            return criteria.getMinimumRating() >= 1 && criteria.getMinimumRating() <= 5 &&
                   criteria.getAutoCompleteAfter() >= 0;
        }
        
        return true; // Valid even with empty fulfillment config
    }

    // Summary method for API responses
    public PolicySummary getSummary() {
        PolicySummary summary = PolicySummary.builder()
                .id(getId().toString())
                .type(type.name().toLowerCase())
                .name(name)
                .description(description)
                .enabled("ACTIVE".equals(status))
                .templateVersion(templateVersion)
                .lastModified(getUpdatedAt() != null ? getUpdatedAt().toString() : null)
                .build();

        if (type == PolicyType.CANCELLATION && cancellation != null) {
            summary.setRulesCount(cancellation.getRules().size());
            summary.setNoShowRefund(cancellation.getNoShowPolicy().getRefundPercentage());
            summary.setProcessingDays(cancellation.getRefundProcessing().getProcessingDays());
        }

        if (type == PolicyType.FULFILLMENT && fulfillment != null) {
            summary.setRequiresConfirmation(fulfillment.getCompletionCriteria().getRequiresCustomerConfirmation());
            summary.setAutoCompleteHours(fulfillment.getCompletionCriteria().getAutoCompleteAfter());
            summary.setPaymentRelease(fulfillment.getPaymentRelease().getReleaseCondition());
            summary.setQualityAssurance(fulfillment.getQualityAssurance().getEnabled());
        }

        return summary;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PolicySummary {
        private String id;
        private String type;
        private String name;
        private String description;
        private Boolean enabled;
        private String templateVersion;
        private String lastModified;
        
        // Cancellation-specific fields
        private Integer rulesCount;
        private Integer noShowRefund;
        private Integer processingDays;
        
        // Fulfillment-specific fields
        private Boolean requiresConfirmation;
        private Integer autoCompleteHours;
        private String paymentRelease;
        private Boolean qualityAssurance;
    }
}