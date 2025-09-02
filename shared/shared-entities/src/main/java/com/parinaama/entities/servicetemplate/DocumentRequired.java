package com.parinaama.entities.servicetemplate;

import com.parinaama.entities.base.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;

/**
 * DocumentRequired entity - Represents customer document requirements for services
 * Includes comprehensive file validation and verification settings
 */
@Entity
@Table(name = "document_required", schema = "core_schema")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DocumentRequired extends BaseEntity {

    @NotBlank
    @Size(max = 100)
    @Column(name = "name", nullable = false)
    private String name;

    @Size(max = 500)
    @Column(name = "description")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false)
    private DocumentType documentType;

    @Column(name = "required")
    @Builder.Default
    private Boolean required = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "category")
    @Builder.Default
    private DocumentCategory category = DocumentCategory.CUSTOMER;

    // File validation settings stored as JSON
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "file_validation", columnDefinition = "jsonb")
    @Builder.Default
    private FileValidation fileValidation = new FileValidation();

    // Document verification settings stored as JSON
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "verification", columnDefinition = "jsonb")
    @Builder.Default
    private Verification verification = new Verification();

    // Usage rules stored as JSON
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "usage_rules", columnDefinition = "jsonb")
    @Builder.Default
    private UsageRules usageRules = new UsageRules();

    // Compliance settings stored as JSON
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "compliance", columnDefinition = "jsonb")
    @Builder.Default
    private Compliance compliance = new Compliance();

    // Display settings stored as JSON
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "display", columnDefinition = "jsonb")
    @Builder.Default
    private Display display = new Display();

    public enum DocumentType {
        IDENTITY,       // Government ID, Passport, Driver's License
        ADDRESS,        // Utility Bill, Bank Statement, Rent Agreement
        BUSINESS,       // GST Certificate, Business License
        FINANCIAL,      // Bank Statement, Cancelled Cheque
        OTHER           // Custom documents
    }

    public enum DocumentCategory {
        CUSTOMER,           // Customer-related documents
        BUSINESS,           // Business-related documents
        SERVICE_SPECIFIC    // Service-specific documents
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FileValidation {
        @Builder.Default
        private List<String> allowedTypes = List.of("pdf", "jpg", "jpeg", "png");
        @Builder.Default
        private Integer maxSize = 5; // MB
        @Builder.Default
        private Double minSize = 0.01; // MB
        @Builder.Default
        private Integer maxFiles = 1;
        @Builder.Default
        private Boolean requireBothSides = false; // for ID cards
        @Builder.Default
        private QualityRequirements qualityRequirements = new QualityRequirements();

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class QualityRequirements {
            @Builder.Default
            private String minResolution = "300x300";
            @Builder.Default
            private Boolean requireColor = false;
            @Builder.Default
            private Boolean allowBlurryImages = false;
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Verification {
        @Builder.Default
        private Boolean autoVerify = false;
        @Builder.Default
        private String verificationMethod = "manual"; // manual, ocr, api
        @Builder.Default
        private List<String> requiredFields = new ArrayList<>(); // fields to extract/verify
        @Builder.Default
        private Boolean expiryCheck = false;
        @Builder.Default
        private Boolean duplicateCheck = true;
        @Builder.Default
        private Boolean thirdPartyVerification = false;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UsageRules {
        @Builder.Default
        private List<String> applicableServices = new ArrayList<>(); // service types this applies to
        @Builder.Default
        private List<String> customerTypes = List.of("all"); // individual, business, enterprise
        @Builder.Default
        private List<String> regions = List.of("all"); // geographical restrictions
        private AgeRestrictions ageRestrictions; // min/max age requirements
        private String conditionalRequirement; // when this becomes required

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class AgeRestrictions {
            private Integer min;
            private Integer max;
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Compliance {
        @Builder.Default
        private Boolean regulatoryRequirement = false;
        @Builder.Default
        private Integer retentionPeriod = 7; // years
        @Builder.Default
        private String dataProtection = "encrypted";
        @Builder.Default
        private List<String> accessRestrictions = new ArrayList<>();
        @Builder.Default
        private Boolean auditTrail = true;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Display {
        private String displayName;
        private String helpText;
        private String placeholder;
        private String uploadInstructions;
        private String exampleImage;
    }

    // Helper methods
    public String getDisplayName() {
        return display.getDisplayName() != null ? display.getDisplayName() : name;
    }

    public String getUploadInstructions() {
        if (display.getUploadInstructions() != null && !display.getUploadInstructions().trim().isEmpty()) {
            return display.getUploadInstructions();
        }

        // Generate default instructions
        StringBuilder instructions = new StringBuilder();
        instructions.append("Upload your ").append(getDisplayName()).append(". ");
        instructions.append("Accepted formats: ").append(String.join(", ", fileValidation.getAllowedTypes()).toUpperCase()).append(". ");
        instructions.append("Maximum size: ").append(fileValidation.getMaxSize()).append("MB. ");

        DocumentConfig config = getDocumentConfig();
        if (config.getBothSidesRequired()) {
            instructions.append("Both front and back sides required. ");
        }

        if (config.getExpiryCheck()) {
            instructions.append("Document should be valid and not expired. ");
        }

        return instructions.toString();
    }

    public DocumentConfig getDocumentConfig() {
        return switch (documentType) {
            case IDENTITY -> DocumentConfig.builder()
                    .allowedTypes(List.of("pdf", "jpg", "jpeg", "png"))
                    .requiredFields(List.of("name", "document_number", "date_of_birth"))
                    .expiryCheck(true)
                    .bothSidesRequired(true)
                    .examples(List.of("Aadhaar Card", "Passport", "Driving License", "Voter ID"))
                    .build();
            case ADDRESS -> DocumentConfig.builder()
                    .allowedTypes(List.of("pdf", "jpg", "jpeg", "png"))
                    .requiredFields(List.of("name", "address", "date"))
                    .expiryCheck(false)
                    .bothSidesRequired(false)
                    .examples(List.of("Utility Bill", "Bank Statement", "Rent Agreement"))
                    .build();
            case BUSINESS -> DocumentConfig.builder()
                    .allowedTypes(List.of("pdf"))
                    .requiredFields(List.of("business_name", "registration_number", "address"))
                    .expiryCheck(false)
                    .bothSidesRequired(false)
                    .examples(List.of("GST Certificate", "Business License", "Shop Act License"))
                    .build();
            case FINANCIAL -> DocumentConfig.builder()
                    .allowedTypes(List.of("pdf", "jpg", "jpeg", "png"))
                    .requiredFields(List.of("account_holder", "account_number", "bank_name"))
                    .expiryCheck(false)
                    .bothSidesRequired(false)
                    .examples(List.of("Bank Statement", "Cancelled Cheque", "Passbook"))
                    .build();
            case OTHER -> DocumentConfig.builder()
                    .allowedTypes(List.of("pdf", "jpg", "jpeg", "png", "doc", "docx"))
                    .requiredFields(new ArrayList<>())
                    .expiryCheck(false)
                    .bothSidesRequired(false)
                    .examples(List.of("Custom Document"))
                    .build();
        };
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DocumentConfig {
        private List<String> allowedTypes;
        private List<String> requiredFields;
        private Boolean expiryCheck;
        private Boolean bothSidesRequired;
        private List<String> examples;
    }

    public boolean isRequiredFor(ServiceContext context) {
        // Check basic requirement
        if (!required) return false;

        // Check service type
        if (!usageRules.getApplicableServices().isEmpty() && 
            !usageRules.getApplicableServices().contains(context.getServiceType())) {
            return false;
        }

        // Check customer type
        if (!usageRules.getCustomerTypes().contains("all") && 
            !usageRules.getCustomerTypes().contains(context.getCustomerType())) {
            return false;
        }

        // Check region
        if (!usageRules.getRegions().contains("all") && 
            !usageRules.getRegions().contains(context.getRegion())) {
            return false;
        }

        // Check age restrictions
        if (usageRules.getAgeRestrictions() != null && context.getCustomerAge() != null) {
            UsageRules.AgeRestrictions ageRestrict = usageRules.getAgeRestrictions();
            if ((ageRestrict.getMin() != null && context.getCustomerAge() < ageRestrict.getMin()) ||
                (ageRestrict.getMax() != null && context.getCustomerAge() > ageRestrict.getMax())) {
                return false;
            }
        }

        return true;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ServiceContext {
        private String serviceType;
        private String customerType;
        private String region;
        private Integer customerAge;
    }

    public List<VerificationCheckItem> getVerificationChecklist() {
        List<VerificationCheckItem> checklist = new ArrayList<>();
        DocumentConfig config = getDocumentConfig();

        config.getRequiredFields().forEach(field -> {
            checklist.add(VerificationCheckItem.builder()
                    .field(field)
                    .required(true)
                    .description("Verify " + field.replace("_", " ") + " is clearly visible and readable")
                    .build());
        });

        if (verification.getExpiryCheck()) {
            checklist.add(VerificationCheckItem.builder()
                    .field("expiry_date")
                    .required(true)
                    .description("Check document is not expired")
                    .build());
        }

        if (verification.getDuplicateCheck()) {
            checklist.add(VerificationCheckItem.builder()
                    .field("duplicate_check")
                    .required(true)
                    .description("Verify document is not already used by another customer")
                    .build());
        }

        return checklist;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VerificationCheckItem {
        private String field;
        private Boolean required;
        private String description;
    }

    // Validation methods
    public boolean isValid() {
        if (name == null || name.trim().isEmpty()) return false;
        if (documentType == null) return false;
        if (fileValidation.getMaxSize() <= 0) return false;
        if (fileValidation.getMaxFiles() <= 0) return false;
        if (fileValidation.getAllowedTypes().isEmpty()) return false;
        if (compliance.getRetentionPeriod() < 0) return false;
        return true;
    }

    public DocumentSummary getSummary() {
        return DocumentSummary.builder()
                .id(getId().toString())
                .name(name)
                .type(documentType.name().toLowerCase())
                .required(required)
                .category(category.name().toLowerCase())
                .allowedTypes(fileValidation.getAllowedTypes())
                .maxSize(fileValidation.getMaxSize())
                .verification(verification.getVerificationMethod())
                .compliance(compliance.getRegulatoryRequirement())
                .build();
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DocumentSummary {
        private String id;
        private String name;
        private String type;
        private Boolean required;
        private String category;
        private List<String> allowedTypes;
        private Integer maxSize;
        private String verification;
        private Boolean compliance;
    }
}