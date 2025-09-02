package com.parinaama.entities.template;

import com.parinaama.entities.base.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Business template entity - defines business types and their requirements
 */
@Entity
@Table(name = "business_templates", schema = "core_schema")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class BusinessTemplate extends BaseEntity {

    @NotBlank
    @Size(max = 100)
    @Column(name = "name", nullable = false)
    private String name;

    @Size(max = 500)
    @Column(name = "description")
    private String description;

    @NotBlank
    @Size(max = 50)
    @Column(name = "category", nullable = false)
    private String category;

    @Size(max = 10)
    @Column(name = "icon")
    private String icon;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "is_deleted")
    @Builder.Default
    private Boolean isDeleted = false;

    @Column(name = "display_order")
    @Builder.Default
    private Integer displayOrder = 0;

    @Size(max = 20)
    @Column(name = "color_scheme")
    private String colorScheme;

    @ElementCollection
    @CollectionTable(
            name = "business_template_service_types",
            schema = "core_schema",
            joinColumns = @JoinColumn(name = "business_template_id")
    )
    @Column(name = "service_type")
    @Builder.Default
    private List<String> supportedServiceTypes = new ArrayList<>();

    @ElementCollection
    @CollectionTable(
            name = "business_template_supported_services",
            schema = "core_schema",
            joinColumns = @JoinColumn(name = "business_template_id")
    )
    @Column(name = "service_template_id")
    @Builder.Default
    private List<String> supportedServiceTemplates = new ArrayList<>();

    // Custom fields for this business template
    @OneToMany(mappedBy = "businessTemplate", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<CustomField> customFields = new ArrayList<>();

    // Banking requirements
    @Column(name = "requires_bank_account")
    @Builder.Default
    private Boolean requiresBankAccount = true;

    @Column(name = "min_bank_accounts")
    @Builder.Default
    private Integer minBankAccounts = 1;

    @Column(name = "max_bank_accounts")
    @Builder.Default
    private Integer maxBankAccounts = 5;

    // Document requirements
    @ElementCollection
    @CollectionTable(
            name = "business_template_required_documents",
            schema = "core_schema",
            joinColumns = @JoinColumn(name = "business_template_id")
    )
    @Column(name = "document_type")
    @Builder.Default
    private List<String> requiredDocuments = new ArrayList<>();

    // Approval workflow configuration
    @Column(name = "approval_workflow_id")
    private String approvalWorkflowId;

    @Column(name = "auto_approve_threshold")
    private Integer autoApproveThreshold;

    // Multi-language support
    @ElementCollection
    @CollectionTable(
            name = "business_template_translations",
            schema = "core_schema",
            joinColumns = @JoinColumn(name = "business_template_id")
    )
    @MapKeyColumn(name = "language_code")
    @Column(name = "translated_name")
    @Builder.Default
    private java.util.Map<String, String> nameTranslations = new java.util.HashMap<>();

    @ElementCollection
    @CollectionTable(
            name = "business_template_description_translations",
            schema = "core_schema",
            joinColumns = @JoinColumn(name = "business_template_id")
    )
    @MapKeyColumn(name = "language_code")
    @Column(name = "translated_description", length = 1000)
    @Builder.Default
    private java.util.Map<String, String> descriptionTranslations = new java.util.HashMap<>();

    // Predefined business template categories
    public static final String CATEGORY_HOSPITALITY = "hospitality";
    public static final String CATEGORY_RELIGIOUS = "religious";
    public static final String CATEGORY_HEALTHCARE = "healthcare";
    public static final String CATEGORY_EDUCATION = "education";
    public static final String CATEGORY_RETAIL = "retail";
    public static final String CATEGORY_SERVICES = "services";
    public static final String CATEGORY_AGRICULTURE = "agriculture";
    public static final String CATEGORY_MANUFACTURING = "manufacturing";

    // Helper methods
    public String getLocalizedName(String languageCode) {
        return nameTranslations.getOrDefault(languageCode, name);
    }

    public String getLocalizedDescription(String languageCode) {
        return descriptionTranslations.getOrDefault(languageCode, description);
    }

    public void addCustomField(CustomField customField) {
        customFields.add(customField);
        customField.setBusinessTemplate(this);
    }

    public void removeCustomField(CustomField customField) {
        customFields.remove(customField);
        customField.setBusinessTemplate(null);
    }
}