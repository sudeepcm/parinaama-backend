package com.parinaama.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Service Template Request DTO for create/update operations
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceTemplateRequest {

    @NotBlank(message = "Template name is required")
    @Size(max = 255, message = "Template name must not exceed 255 characters")
    private String name;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    @Size(max = 20, message = "Version must not exceed 20 characters")
    private String version;

    @NotNull(message = "Status is required")
    private String status;

    // Component Configuration
    private List<FieldConfigurationRequest> fieldConfiguration;

    // Component References
    private List<String> bookingUnits;
    private String cancellationPolicy;
    private String fulfillmentPolicy;
    private List<String> documentRequirements;
    private String consentLetterTemplate;

    // Service Properties
    private List<ServicePropertyConfigRequest> serviceProperties;

    // Configuration
    private TemplateConfigurationRequest configuration;

    // Metadata
    private TemplateMetadataRequest metadata;

    // Validation Rules
    private ValidationRulesRequest validationRules;

    // Nested Request DTOs
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FieldConfigurationRequest {
        @NotBlank(message = "Field ID is required")
        private String fieldId;
        private Integer order;
        private String groupId;
        private Boolean required;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ServicePropertyConfigRequest {
        @NotBlank(message = "Property ID is required")
        private String id;
        @NotBlank(message = "Property name is required")
        private String name;
        @NotBlank(message = "Property label is required")
        private String label;
        @NotBlank(message = "Property type is required")
        private String type;
        private String description;
        private Boolean required;
        private Object defaultValue;
        private Map<String, Object> config;
        private Map<String, Object> metadata;
        private Integer order;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TemplateConfigurationRequest {
        private String serviceType;
        private List<String> customerTypes;
        private List<String> geographicScope;
        private BookingFlowRequest bookingFlow;
        private PaymentRequest payment;
        private DeliveryRequest delivery;
        private QualityAssuranceRequest qualityAssurance;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BookingFlowRequest {
        private Boolean requiresApproval;
        private Boolean autoConfirmation;
        private Integer advanceBookingDays;
        private Integer minimumNotice;
        private Boolean allowModifications;
        private Boolean allowCancellations;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaymentRequest {
        private String paymentTiming;
        private List<String> paymentMethods;
        private Integer advancePaymentPercentage;
        private String refundPolicy;
        private TaxConfigurationRequest taxConfiguration;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TaxConfigurationRequest {
        private Boolean gstApplicable;
        private Integer gstRate;
        private Boolean includeInPrice;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeliveryRequest {
        private String serviceLocation;
        private Integer serviceRadius;
        private Integer timeSlotDuration;
        private Integer bufferTime;
        private List<Integer> serviceDays;
        private WorkingHoursRequest workingHours;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WorkingHoursRequest {
        private String start;
        private String end;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class QualityAssuranceRequest {
        private Boolean requiresPhotos;
        private Boolean customerRating;
        private Boolean followUpEnabled;
        private List<String> qualityChecks;
        private SlaTargetsRequest slaTargets;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SlaTargetsRequest {
        private Integer responseTime;
        private Integer completionTime;
        private java.math.BigDecimal customerSatisfaction;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TemplateMetadataRequest {
        private List<String> tags;
        private Boolean isSystemTemplate;
        private String visibility;
        private Boolean approvalRequired;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ValidationRulesRequest {
        private List<String> requiredComponents;
        private Integer minimumFields;
        private Boolean requiresConsentLetter;
        private Boolean requiresDocuments;
        private List<String> customValidations;
    }
}