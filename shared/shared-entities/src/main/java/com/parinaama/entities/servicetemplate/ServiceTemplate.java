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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ServiceTemplate entity - Complete service configuration package
 * Combines dynamic fields, booking units, policies, documents, and consent letters
 */
@Entity
@Table(name = "service_templates", schema = "core_schema")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ServiceTemplate extends BaseEntity {

    @NotBlank
    @Size(max = 255)
    @Column(name = "name", nullable = false)
    private String name;

    @Size(max = 1000)
    @Column(name = "description")
    private String description;

    @Size(max = 20)
    @Column(name = "template_version")
    @Builder.Default
    private String templateVersion = "1.0.0";

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    @Builder.Default
    private TemplateStatus status = TemplateStatus.DRAFT;

    // Component Configuration - Field configurations with ordering support
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "field_configuration", columnDefinition = "jsonb")
    @Builder.Default
    private List<FieldConfiguration> fieldConfiguration = new ArrayList<>();

    // Component References - IDs of reusable components
    @ElementCollection
    @CollectionTable(
            name = "service_template_booking_units",
            schema = "core_schema",
            joinColumns = @JoinColumn(name = "service_template_id")
    )
    @Column(name = "booking_unit_id")
    @Builder.Default
    private List<String> bookingUnits = new ArrayList<>();

    @Column(name = "cancellation_policy_id")
    private String cancellationPolicy;

    @Column(name = "fulfillment_policy_id")
    private String fulfillmentPolicy;

    @ElementCollection
    @CollectionTable(
            name = "service_template_document_requirements",
            schema = "core_schema",
            joinColumns = @JoinColumn(name = "service_template_id")
    )
    @Column(name = "document_required_id")
    @Builder.Default
    private List<String> documentRequirements = new ArrayList<>();

    @Column(name = "consent_letter_template_id")
    private String consentLetterTemplate;

    // Service Properties - Dynamic service characteristics
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "service_properties", columnDefinition = "jsonb")
    @Builder.Default
    private List<ServicePropertyConfig> serviceProperties = new ArrayList<>();

    // Template Configuration
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "configuration", columnDefinition = "jsonb")
    @Builder.Default
    private TemplateConfiguration configuration = new TemplateConfiguration();

    // Usage and Analytics
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "analytics", columnDefinition = "jsonb")
    @Builder.Default
    private TemplateAnalytics analytics = new TemplateAnalytics();

    // Template Metadata
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    @Builder.Default
    private TemplateMetadata metadata = new TemplateMetadata();

    // Template Validation Rules
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "validation_rules", columnDefinition = "jsonb")
    @Builder.Default
    private ValidationRules validationRules = new ValidationRules();

    // Enums and Inner Classes
    public enum TemplateStatus {
        DRAFT, ACTIVE, INACTIVE, ARCHIVED
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FieldConfiguration {
        private String fieldId;
        private Integer order;
        private String groupId;
        private Boolean required;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ServicePropertyConfig {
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
    public static class TemplateConfiguration {
        @Builder.Default
        private String serviceType = "on_demand"; // on_demand, scheduled, subscription

        @Builder.Default
        private List<String> customerTypes = List.of("individual"); // individual, business, enterprise

        @Builder.Default
        private List<String> geographicScope = List.of("local"); // local, regional, national

        @Builder.Default
        private BookingFlow bookingFlow = new BookingFlow();

        @Builder.Default
        private Payment payment = new Payment();

        @Builder.Default
        private Delivery delivery = new Delivery();

        @Builder.Default
        private QualityAssurance qualityAssurance = new QualityAssurance();

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class BookingFlow {
            @Builder.Default
            private Boolean requiresApproval = false;
            @Builder.Default
            private Boolean autoConfirmation = true;
            @Builder.Default
            private Integer advanceBookingDays = 30;
            @Builder.Default
            private Integer minimumNotice = 2; // hours
            @Builder.Default
            private Boolean allowModifications = true;
            @Builder.Default
            private Boolean allowCancellations = true;
        }

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Payment {
            @Builder.Default
            private String paymentTiming = "on_booking"; // on_booking, on_completion, split
            @Builder.Default
            private List<String> paymentMethods = List.of("card", "upi", "wallet");
            @Builder.Default
            private Integer advancePaymentPercentage = 100;
            @Builder.Default
            private String refundPolicy = "standard";
            @Builder.Default
            private TaxConfiguration taxConfiguration = new TaxConfiguration();

            @Data
            @Builder
            @NoArgsConstructor
            @AllArgsConstructor
            public static class TaxConfiguration {
                @Builder.Default
                private Boolean gstApplicable = true;
                @Builder.Default
                private Integer gstRate = 18;
                @Builder.Default
                private Boolean includeInPrice = true;
            }
        }

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Delivery {
            @Builder.Default
            private String serviceLocation = "customer_location"; // customer_location, service_center, remote
            @Builder.Default
            private Integer serviceRadius = 50; // km
            @Builder.Default
            private Integer timeSlotDuration = 60; // minutes
            @Builder.Default
            private Integer bufferTime = 15; // minutes between slots
            @Builder.Default
            private List<Integer> serviceDays = List.of(1, 2, 3, 4, 5, 6); // Monday to Saturday
            @Builder.Default
            private WorkingHours workingHours = new WorkingHours();

            @Data
            @Builder
            @NoArgsConstructor
            @AllArgsConstructor
            public static class WorkingHours {
                @Builder.Default
                private String start = "09:00";
                @Builder.Default
                private String end = "18:00";
            }
        }

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class QualityAssurance {
            @Builder.Default
            private Boolean requiresPhotos = false;
            @Builder.Default
            private Boolean customerRating = true;
            @Builder.Default
            private Boolean followUpEnabled = true;
            @Builder.Default
            private List<String> qualityChecks = new ArrayList<>();
            @Builder.Default
            private SlaTargets slaTargets = new SlaTargets();

            @Data
            @Builder
            @NoArgsConstructor
            @AllArgsConstructor
            public static class SlaTargets {
                @Builder.Default
                private Integer responseTime = 24; // hours
                @Builder.Default
                private Integer completionTime = 48; // hours
                @Builder.Default
                private BigDecimal customerSatisfaction = BigDecimal.valueOf(4.0); // out of 5
            }
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TemplateAnalytics {
        @Builder.Default
        private Long totalBookings = 0L;
        @Builder.Default
        private Long activeEnterprises = 0L;
        @Builder.Default
        private BigDecimal averageRating = BigDecimal.ZERO;
        @Builder.Default
        private BigDecimal conversionRate = BigDecimal.ZERO;
        @Builder.Default
        private BigDecimal revenueGenerated = BigDecimal.ZERO;
        private String lastUsed;
        @Builder.Default
        private Integer popularityScore = 0;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TemplateMetadata {
        private String createdBy;
        private String modifiedBy;
        @Builder.Default
        private List<String> tags = new ArrayList<>();
        @Builder.Default
        private Boolean isSystemTemplate = false;
        @Builder.Default
        private String visibility = "public"; // public, private, restricted
        @Builder.Default
        private Boolean approvalRequired = false;
        private String approvedBy;
        private String approvedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ValidationRules {
        @Builder.Default
        private List<String> requiredComponents = List.of("dynamicFields", "bookingUnits");
        @Builder.Default
        private Integer minimumFields = 3;
        @Builder.Default
        private Boolean requiresConsentLetter = false;
        @Builder.Default
        private Boolean requiresDocuments = false;
        @Builder.Default
        private List<String> customValidations = new ArrayList<>();
    }

    // Helper methods
    public void addFieldConfiguration(String fieldId, Integer order, String groupId, Boolean required) {
        FieldConfiguration config = FieldConfiguration.builder()
                .fieldId(fieldId)
                .order(order != null ? order : fieldConfiguration.size())
                .groupId(groupId)
                .required(required != null ? required : false)
                .build();
        fieldConfiguration.add(config);
    }

    public void removeFieldConfiguration(String fieldId) {
        fieldConfiguration.removeIf(config -> config.getFieldId().equals(fieldId));
    }

    public void addServiceProperty(ServicePropertyConfig property) {
        if (property.getOrder() == null) {
            property.setOrder(serviceProperties.size());
        }
        serviceProperties.add(property);
    }

    public void removeServiceProperty(String propertyId) {
        serviceProperties.removeIf(prop -> prop.getId().equals(propertyId));
    }

    public void addBookingUnit(String bookingUnitId) {
        if (!bookingUnits.contains(bookingUnitId)) {
            bookingUnits.add(bookingUnitId);
        }
    }

    public void removeBookingUnit(String bookingUnitId) {
        bookingUnits.remove(bookingUnitId);
    }

    public void addDocumentRequirement(String documentId) {
        if (!documentRequirements.contains(documentId)) {
            documentRequirements.add(documentId);
        }
    }

    public void removeDocumentRequirement(String documentId) {
        documentRequirements.remove(documentId);
    }

    public boolean isReadyForDeployment() {
        return status == TemplateStatus.ACTIVE &&
                !fieldConfiguration.isEmpty() &&
                !bookingUnits.isEmpty() &&
                cancellationPolicy != null &&
                fulfillmentPolicy != null &&
                (!validationRules.getRequiresConsentLetter() || consentLetterTemplate != null) &&
                (!validationRules.getRequiresDocuments() || !documentRequirements.isEmpty());
    }

    public int getComponentCount() {
        return fieldConfiguration.size() +
                bookingUnits.size() +
                (cancellationPolicy != null ? 1 : 0) +
                (fulfillmentPolicy != null ? 1 : 0) +
                documentRequirements.size() +
                (consentLetterTemplate != null ? 1 : 0);
    }
}