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
import java.util.Map;

/**
 * DynamicField entity - Represents configurable form fields for service templates
 * Supports 13 field types matching the frontend implementation
 */
@Entity
@Table(name = "dynamic_fields", schema = "core_schema")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DynamicField extends BaseEntity {

    @NotBlank
    @Size(max = 100)
    @Column(name = "name", nullable = false)
    private String name;

    @NotBlank
    @Size(max = 100)
    @Column(name = "label", nullable = false)
    private String label;

    @Enumerated(EnumType.STRING)
    @Column(name = "field_type", nullable = false)
    private FieldType type;

    @Size(max = 200)
    @Column(name = "placeholder")
    private String placeholder;

    @Size(max = 500)
    @Column(name = "description")
    private String description;

    @Column(name = "required")
    @Builder.Default
    private Boolean required = false;

    @Size(max = 50)
    @Column(name = "group_id")
    private String groupId;

    @Column(name = "display_order")
    @Builder.Default
    private Integer order = 0;

    // Field Configuration - stored as JSON for flexibility
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "config", columnDefinition = "jsonb")
    @Builder.Default
    private FieldConfig config = new FieldConfig();

    // Validation Rules - stored as JSON
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "validation", columnDefinition = "jsonb")
    @Builder.Default
    private ValidationConfig validation = new ValidationConfig();

    // Conditional Logic - stored as JSON
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "conditional", columnDefinition = "jsonb")
    @Builder.Default
    private ConditionalConfig conditional = new ConditionalConfig();

    // Options for dropdown, radio, checkbox fields - stored as JSON
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "options", columnDefinition = "jsonb")
    @Builder.Default
    private List<FieldOption> options = new ArrayList<>();

    // Default Value - stored as JSON to handle different types
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "default_value", columnDefinition = "jsonb")
    private Object defaultValue;

    // Field Types matching the frontend implementation
    public enum FieldType {
        TEXT,           // Single line text input
        EMAIL,          // Email address input
        PHONE,          // Phone number input
        NUMBER,         // Numeric input
        DROPDOWN,       // Single selection dropdown
        RADIO,          // Radio button selection
        CHECKBOX,       // Checkbox selection
        DATE,           // Date picker
        TIME,           // Time picker
        FILE,           // File upload
        TEXTAREA,       // Multi-line text input
        ADDRESS,        // Address input with components
        SIGNATURE       // Digital signature input
    }

    // Field Configuration class
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FieldConfig {
        // Text/Textarea specific
        private Boolean multiline;
        private Integer maxLength;
        private Integer minLength;
        private String pattern;

        // Number specific
        private Double min;
        private Double max;
        private Double step;
        private Boolean allowDecimal;

        // Email specific
        private Boolean validateDomain;

        // Phone specific
        private String countryCode;
        private String format;

        // Dropdown/Radio/Checkbox specific
        private Boolean searchable;
        private Boolean multiple;
        private String layout; // vertical, horizontal

        // Date/Time specific
        private String dateFormat;
        private Boolean allowPast;
        private Boolean allowFuture;
        private String timeFormat; // 12h, 24h
        private Integer timeStep;

        // File specific
        private Integer maxSize; // MB
        private List<String> allowedTypes;
        private Boolean multipleFiles;

        // Address specific
        private Boolean includePin;
        private Boolean includeState;
        private Boolean includeCountry;
        private Boolean autoComplete;

        // Signature specific
        private Integer width;
        private Integer height;

        // Textarea specific
        private Integer rows;
        private Integer maxRows;
    }

    // Validation Configuration
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ValidationConfig {
        @Builder.Default
        private Boolean required = false;
        private Integer minLength;
        private Integer maxLength;
        private String pattern;
        private Double min;
        private Double max;
        @Builder.Default
        private List<CustomRule> customRules = new ArrayList<>();

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class CustomRule {
            private String rule;
            private String message;
            private Map<String, Object> params;
        }
    }

    // Conditional Logic Configuration
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ConditionalConfig {
        @Builder.Default
        private Boolean enabled = false;
        private String dependsOn;
        @Builder.Default
        private String operator = "equals"; // equals, not_equals, contains, greater_than, less_than
        private Object value;
        @Builder.Default
        private String action = "show"; // show, hide, require, disable
    }

    // Field Option for dropdowns, radio, checkboxes
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FieldOption {
        private String value;
        private String label;
        @Builder.Default
        private Boolean isDefault = false;
        @Builder.Default
        private Boolean isDisabled = false;
        private String group;
        private String description;
    }

    // Helper methods
    public boolean requiresOptions() {
        return type == FieldType.DROPDOWN || 
               type == FieldType.RADIO || 
               type == FieldType.CHECKBOX;
    }

    public boolean isFileUploadField() {
        return type == FieldType.FILE;
    }

    public void addOption(String value, String label) {
        addOption(value, label, false, false, null, null);
    }

    public void addOption(String value, String label, boolean isDefault, boolean isDisabled, String group, String description) {
        FieldOption option = FieldOption.builder()
                .value(value)
                .label(label)
                .isDefault(isDefault)
                .isDisabled(isDisabled)
                .group(group)
                .description(description)
                .build();
        options.add(option);
    }

    public void removeOption(String value) {
        options.removeIf(option -> option.getValue().equals(value));
    }

    public void setConditionalLogic(String dependsOnField, String operator, Object value, String action) {
        this.conditional = ConditionalConfig.builder()
                .enabled(true)
                .dependsOn(dependsOnField)
                .operator(operator)
                .value(value)
                .action(action)
                .build();
    }

    public void clearConditionalLogic() {
        this.conditional = ConditionalConfig.builder()
                .enabled(false)
                .build();
    }

    public boolean hasConditionalLogic() {
        return conditional.getEnabled() != null && conditional.getEnabled() &&
               conditional.getDependsOn() != null && !conditional.getDependsOn().trim().isEmpty();
    }

    public boolean isValid() {
        if (name == null || name.trim().isEmpty()) return false;
        if (label == null || label.trim().isEmpty()) return false;
        if (type == null) return false;
        if (requiresOptions() && (options == null || options.isEmpty())) return false;
        return true;
    }

    public FieldConfig getDefaultConfigForType() {
        FieldConfig defaultConfig = new FieldConfig();
        
        switch (type) {
            case TEXT -> {
                defaultConfig.setMultiline(false);
                defaultConfig.setMaxLength(255);
            }
            case EMAIL -> defaultConfig.setValidateDomain(false);
            case PHONE -> {
                defaultConfig.setCountryCode("+91");
                defaultConfig.setFormat("indian");
            }
            case NUMBER -> {
                defaultConfig.setAllowDecimal(false);
                defaultConfig.setStep(1.0);
            }
            case DROPDOWN -> {
                defaultConfig.setSearchable(false);
                defaultConfig.setMultiple(false);
            }
            case RADIO -> defaultConfig.setLayout("vertical");
            case CHECKBOX -> {
                defaultConfig.setLayout("vertical");
                defaultConfig.setMultiple(true);
            }
            case DATE -> {
                defaultConfig.setDateFormat("DD/MM/YYYY");
                defaultConfig.setAllowPast(true);
                defaultConfig.setAllowFuture(true);
            }
            case TIME -> {
                defaultConfig.setTimeFormat("24h");
                defaultConfig.setTimeStep(15);
            }
            case FILE -> {
                defaultConfig.setMaxSize(5);
                defaultConfig.setAllowedTypes(List.of("pdf", "jpg", "jpeg", "png"));
                defaultConfig.setMultipleFiles(false);
            }
            case TEXTAREA -> {
                defaultConfig.setRows(4);
                defaultConfig.setMaxRows(10);
                defaultConfig.setMaxLength(1000);
            }
            case ADDRESS -> {
                defaultConfig.setIncludePin(true);
                defaultConfig.setIncludeState(true);
                defaultConfig.setIncludeCountry(false);
                defaultConfig.setAutoComplete(true);
            }
            case SIGNATURE -> {
                defaultConfig.setWidth(300);
                defaultConfig.setHeight(150);
            }
        }
        
        return defaultConfig;
    }
}