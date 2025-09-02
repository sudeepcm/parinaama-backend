package com.parinaama.entities.template;

import com.parinaama.entities.base.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom field definition for business templates
 * Based on the 16+ field types from the frontend implementation
 */
@Entity
@Table(name = "custom_fields", schema = "core_schema")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class CustomField extends BaseEntity {

    @NotBlank
    @Size(max = 100)
    @Column(name = "field_name", nullable = false)
    private String fieldName;

    @NotBlank
    @Size(max = 100)
    @Column(name = "field_key", nullable = false)
    private String fieldKey;

    @Size(max = 500)
    @Column(name = "description")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "field_type", nullable = false)
    private FieldType fieldType;

    @Column(name = "is_required")
    @Builder.Default
    private Boolean isRequired = false;

    @Column(name = "display_order")
    @Builder.Default
    private Integer displayOrder = 0;

    @Size(max = 200)
    @Column(name = "placeholder_text")
    private String placeholderText;

    @Size(max = 500)
    @Column(name = "help_text")
    private String helpText;

    @Size(max = 200)
    @Column(name = "default_value")
    private String defaultValue;

    // Validation rules
    @Column(name = "min_length")
    private Integer minLength;

    @Column(name = "max_length")
    private Integer maxLength;

    @Column(name = "min_value")
    private Double minValue;

    @Column(name = "max_value")
    private Double maxValue;

    @Size(max = 500)
    @Column(name = "validation_pattern")
    private String validationPattern;

    @Size(max = 200)
    @Column(name = "validation_message")
    private String validationMessage;

    // Options for dropdown, multi_select, radio, checkbox
    @ElementCollection
    @CollectionTable(
            name = "custom_field_options",
            schema = "core_schema",
            joinColumns = @JoinColumn(name = "custom_field_id")
    )
    @OrderColumn(name = "option_order")
    @Builder.Default
    private List<FieldOption> options = new ArrayList<>();

    // File upload specific settings
    @ElementCollection
    @CollectionTable(
            name = "custom_field_allowed_file_types",
            schema = "core_schema",
            joinColumns = @JoinColumn(name = "custom_field_id")
    )
    @Column(name = "file_type")
    @Builder.Default
    private List<String> allowedFileTypes = new ArrayList<>();

    @Column(name = "max_file_size_mb")
    private Integer maxFileSizeMb;

    @Column(name = "max_files")
    private Integer maxFiles;

    // Conditional visibility
    @Column(name = "conditional_field_key")
    private String conditionalFieldKey;

    @Column(name = "conditional_value")
    private String conditionalValue;

    @Enumerated(EnumType.STRING)
    @Column(name = "conditional_operator")
    private ConditionalOperator conditionalOperator;

    // Relationship to business template
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_template_id")
    private BusinessTemplate businessTemplate;

    // Multi-language support
    @ElementCollection
    @CollectionTable(
            name = "custom_field_name_translations",
            schema = "core_schema",
            joinColumns = @JoinColumn(name = "custom_field_id")
    )
    @MapKeyColumn(name = "language_code")
    @Column(name = "translated_name")
    @Builder.Default
    private java.util.Map<String, String> nameTranslations = new java.util.HashMap<>();

    @ElementCollection
    @CollectionTable(
            name = "custom_field_help_text_translations",
            schema = "core_schema",
            joinColumns = @JoinColumn(name = "custom_field_id")
    )
    @MapKeyColumn(name = "language_code")
    @Column(name = "translated_help_text", length = 1000)
    @Builder.Default
    private java.util.Map<String, String> helpTextTranslations = new java.util.HashMap<>();

    /**
     * Field types matching the frontend implementation
     */
    public enum FieldType {
        TEXT,
        TEXTAREA,
        NUMBER,
        EMAIL,
        PHONE,
        URL,
        DROPDOWN,
        MULTI_SELECT,
        RADIO,
        CHECKBOX,
        DATE,
        TIME,
        DATETIME,
        MONTH,
        FILE_UPLOAD,
        IMAGE_UPLOAD,
        SIGNATURE
    }

    public enum ConditionalOperator {
        EQUALS,
        NOT_EQUALS,
        CONTAINS,
        NOT_CONTAINS,
        GREATER_THAN,
        LESS_THAN,
        IS_EMPTY,
        IS_NOT_EMPTY
    }

    // Helper methods
    public String getLocalizedName(String languageCode) {
        return nameTranslations.getOrDefault(languageCode, fieldName);
    }

    public String getLocalizedHelpText(String languageCode) {
        return helpTextTranslations.getOrDefault(languageCode, helpText);
    }

    public void addOption(String value, String label) {
        FieldOption option = new FieldOption();
        option.setValue(value);
        option.setLabel(label);
        // Order is automatically managed by @OrderColumn
        options.add(option);
    }

    public boolean isFileUploadField() {
        return fieldType == FieldType.FILE_UPLOAD || fieldType == FieldType.IMAGE_UPLOAD;
    }

    public boolean hasOptions() {
        return fieldType == FieldType.DROPDOWN || 
               fieldType == FieldType.MULTI_SELECT || 
               fieldType == FieldType.RADIO || 
               fieldType == FieldType.CHECKBOX;
    }
}