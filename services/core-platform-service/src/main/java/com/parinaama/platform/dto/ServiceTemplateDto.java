package com.parinaama.platform.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Service Template DTO for API responses
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ServiceTemplateDto {

    private UUID id;
    private String name;
    private String description;
    private String version;
    private String status;
    
    // Component Configuration
    private List<FieldConfigurationDto> fieldConfiguration;
    
    // Component References
    private List<String> bookingUnits;
    private String cancellationPolicy;
    private String fulfillmentPolicy;
    private List<String> documentRequirements;
    private String consentLetterTemplate;
    
    // Service Properties
    private List<ServicePropertyConfigDto> serviceProperties;
    
    // Configuration
    private TemplateConfigurationDto configuration;
    
    // Analytics
    private TemplateAnalyticsDto analytics;
    
    // Metadata
    private TemplateMetadataDto metadata;
    
    // Validation Rules
    private ValidationRulesDto validationRules;
    
    // Audit fields
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
    
    // Computed fields
    private Boolean readyForDeployment;
    private Integer componentCount;
    
    // Nested DTOs
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FieldConfigurationDto {
        private String fieldId;
        private Integer order;
        private String groupId;
        private Boolean required;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ServicePropertyConfigDto {
        private String id;
        private String name;
        private String label;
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
    public static class TemplateConfigurationDto {
        private String serviceType;
        private List<String> customerTypes;
        private List<String> geographicScope;
        private BookingFlowDto bookingFlow;
        private PaymentDto payment;
        private DeliveryDto delivery;
        private QualityAssuranceDto qualityAssurance;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BookingFlowDto {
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
    public static class PaymentDto {
        private String paymentTiming;
        private List<String> paymentMethods;
        private Integer advancePaymentPercentage;
        private String refundPolicy;
        private TaxConfigurationDto taxConfiguration;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TaxConfigurationDto {
        private Boolean gstApplicable;
        private Integer gstRate;
        private Boolean includeInPrice;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeliveryDto {
        private String serviceLocation;
        private Integer serviceRadius;
        private Integer timeSlotDuration;
        private Integer bufferTime;
        private List<Integer> serviceDays;
        private WorkingHoursDto workingHours;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WorkingHoursDto {
        private String start;
        private String end;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class QualityAssuranceDto {
        private Boolean requiresPhotos;
        private Boolean customerRating;
        private Boolean followUpEnabled;
        private List<String> qualityChecks;
        private SlaTargetsDto slaTargets;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SlaTargetsDto {
        private Integer responseTime;
        private Integer completionTime;
        private BigDecimal customerSatisfaction;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TemplateAnalyticsDto {
        private Long totalBookings;
        private Long activeEnterprises;
        private BigDecimal averageRating;
        private BigDecimal conversionRate;
        private BigDecimal revenueGenerated;
        private String lastUsed;
        private Integer popularityScore;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TemplateMetadataDto {
        private String createdBy;
        private String modifiedBy;
        private List<String> tags;
        private Boolean isSystemTemplate;
        private String visibility;
        private Boolean approvalRequired;
        private String approvedBy;
        private String approvedAt;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ValidationRulesDto {
        private List<String> requiredComponents;
        private Integer minimumFields;
        private Boolean requiresConsentLetter;
        private Boolean requiresDocuments;
        private List<String> customValidations;
    }
}