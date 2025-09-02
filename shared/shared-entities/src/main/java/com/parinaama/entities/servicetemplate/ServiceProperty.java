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
 * ServiceProperty entity - Configurable service characteristics and properties
 * Supports 17+ property types with type-specific validation and configuration
 */
@Entity
@Table(name = "service_properties", schema = "core_schema")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ServiceProperty extends BaseEntity {

    @NotBlank
    @Size(max = 100)
    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @NotBlank
    @Size(max = 255)
    @Column(name = "label", nullable = false)
    private String label;

    @Enumerated(EnumType.STRING)
    @Column(name = "property_type", nullable = false)
    private PropertyType propertyType;

    @Size(max = 1000)
    @Column(name = "description")
    private String description;

    @Column(name = "required")
    @Builder.Default
    private Boolean required = false;

    @Column(name = "display_order")
    @Builder.Default
    private Integer order = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "category")
    @Builder.Default
    private PropertyCategory category = PropertyCategory.CORE;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    @Builder.Default
    private PropertyStatus status = PropertyStatus.ACTIVE;

    // Default value (stored as JSON to support different data types)
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "default_value", columnDefinition = "jsonb")
    private Object defaultValue;

    // Type-specific configuration and validation rules
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "type_config", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> typeConfig = new HashMap<>();

    // Validation rules and constraints
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "validation_rules", columnDefinition = "jsonb")
    @Builder.Default
    private ValidationRules validationRules = new ValidationRules();

    // UI configuration for rendering
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "ui_config", columnDefinition = "jsonb")
    @Builder.Default
    private UiConfiguration uiConfig = new UiConfiguration();

    // Property metadata and analytics
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    @Builder.Default
    private PropertyMetadata metadata = new PropertyMetadata();

    // Conditional logic for showing/hiding property
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "conditional_logic", columnDefinition = "jsonb")
    @Builder.Default
    private ConditionalLogic conditionalLogic = new ConditionalLogic();

    // Enums
    public enum PropertyType {
        // Basic Types
        TEXT,
        TEXTAREA,
        NUMBER,
        BOOLEAN,
        EMAIL,
        PHONE,
        URL,
        PASSWORD,

        // Selection Types  
        SELECT,
        MULTI_SELECT,
        RADIO,
        CHECKBOX,

        // Date and Time
        DATE,
        TIME,
        DATETIME,

        // Numeric Ranges
        NUMBER_RANGE,
        CURRENCY,

        // File and Media
        IMAGE,
        IMAGE_ARRAY,
        FILE,
        FILE_ARRAY,

        // Complex Types
        ADDRESS,
        COLOR,
        JSON,
        TEXT_ARRAY,

        // Special Types
        RATING,
        SLIDER,
        TAGS
    }

    public enum PropertyCategory {
        CORE,           // Essential service properties
        PRICING,        // Price-related properties
        SPECIFICATIONS, // Technical specifications
        CUSTOMER,       // Customer requirements
        QUALITY,        // Quality and warranty
        CUSTOMIZATION,  // Add-ons and customizations
        LOCATION,       // Location and delivery
        SCHEDULING,     // Time and scheduling
        LEGAL,         // Legal and compliance
        MARKETING      // Marketing and promotion
    }

    public enum PropertyStatus {
        ACTIVE, INACTIVE, DEPRECATED
    }

    // Inner Classes
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ValidationRules {
        // Text validation
        private Integer minLength;
        private Integer maxLength;
        private String pattern; // Regex pattern
        
        // Number validation
        private BigDecimal minValue;
        private BigDecimal maxValue;
        private BigDecimal step;
        
        // Array validation
        private Integer minItems;
        private Integer maxItems;
        
        // File validation
        private Long maxFileSize; // in bytes
        @Builder.Default
        private List<String> allowedFileTypes = new ArrayList<>();
        
        // Selection validation
        @Builder.Default
        private List<SelectOption> options = new ArrayList<>();
        
        // Custom validation
        @Builder.Default
        private List<String> customValidators = new ArrayList<>();
        
        @Builder.Default
        private Boolean allowCustomValue = false; // For select types

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class SelectOption {
            private String value;
            private String label;
            private String description;
            private Boolean disabled;
            private String iconUrl;
            private Map<String, Object> metadata;
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UiConfiguration {
        @Builder.Default
        private String placeholder = "";
        
        @Builder.Default
        private String helpText = "";
        
        @Builder.Default
        private String unit = "";
        
        @Builder.Default
        private Boolean showLabel = true;
        
        @Builder.Default
        private Boolean inline = false;
        
        @Builder.Default
        private String size = "medium"; // small, medium, large
        
        @Builder.Default
        private String variant = "default"; // default, outlined, filled
        
        // Icon and styling
        private String iconName;
        private String iconPosition; // left, right
        
        // Grid layout
        @Builder.Default
        private Integer columnSpan = 1;
        
        @Builder.Default
        private Integer rowSpan = 1;
        
        // Conditional styling
        @Builder.Default
        private Map<String, String> conditionalStyles = new HashMap<>();
        
        // Custom CSS classes
        @Builder.Default
        private List<String> cssClasses = new ArrayList<>();
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PropertyMetadata {
        private String createdBy;
        private String lastModifiedBy;
        
        @Builder.Default
        private List<String> tags = new ArrayList<>();
        
        @Builder.Default
        private Integer usageCount = 0;
        
        @Builder.Default
        private Double averageRating = 0.0;
        
        @Builder.Default
        private Boolean isSystemProperty = false;
        
        @Builder.Default
        private Boolean isTemplate = false;
        
        @Builder.Default
        private String visibility = "public"; // public, private, restricted
        
        // Analytics
        @Builder.Default
        private Map<String, Long> usageByService = new HashMap<>();
        
        private String lastUsed;
        
        @Builder.Default
        private List<String> relatedProperties = new ArrayList<>();
        
        // Localization
        @Builder.Default
        private Map<String, LocalizedContent> translations = new HashMap<>();

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class LocalizedContent {
            private String label;
            private String description;
            private String placeholder;
            private String helpText;
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ConditionalLogic {
        @Builder.Default
        private Boolean enabled = false;
        
        @Builder.Default
        private String operator = "AND"; // AND, OR
        
        @Builder.Default
        private List<Condition> conditions = new ArrayList<>();
        
        @Builder.Default
        private String action = "show"; // show, hide, enable, disable, required

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Condition {
            private String propertyName;
            private String operator; // equals, not_equals, contains, greater_than, less_than, etc.
            private Object value;
            private String logicalOperator; // AND, OR (for chaining conditions)
        }
    }

    // Helper Methods

    /**
     * Create a text property with validation
     */
    public static ServiceProperty createTextProperty(String name, String label, 
                                                   Integer maxLength, String pattern, 
                                                   PropertyCategory category) {
        return ServiceProperty.builder()
                .name(name)
                .label(label)
                .propertyType(PropertyType.TEXT)
                .category(category != null ? category : PropertyCategory.CORE)
                .validationRules(ValidationRules.builder()
                        .maxLength(maxLength)
                        .pattern(pattern)
                        .build())
                .build();
    }

    /**
     * Create a number property with range validation
     */
    public static ServiceProperty createNumberProperty(String name, String label, 
                                                     BigDecimal min, BigDecimal max, 
                                                     String unit, PropertyCategory category) {
        return ServiceProperty.builder()
                .name(name)
                .label(label)
                .propertyType(PropertyType.NUMBER)
                .category(category != null ? category : PropertyCategory.CORE)
                .validationRules(ValidationRules.builder()
                        .minValue(min)
                        .maxValue(max)
                        .build())
                .uiConfig(UiConfiguration.builder()
                        .unit(unit != null ? unit : "")
                        .build())
                .build();
    }

    /**
     * Create a select property with options
     */
    public static ServiceProperty createSelectProperty(String name, String label, 
                                                     List<ValidationRules.SelectOption> options, 
                                                     PropertyCategory category) {
        return ServiceProperty.builder()
                .name(name)
                .label(label)
                .propertyType(PropertyType.SELECT)
                .category(category != null ? category : PropertyCategory.CORE)
                .validationRules(ValidationRules.builder()
                        .options(options != null ? options : new ArrayList<>())
                        .build())
                .build();
    }

    /**
     * Create a boolean property
     */
    public static ServiceProperty createBooleanProperty(String name, String label, 
                                                      Boolean defaultValue, 
                                                      PropertyCategory category) {
        return ServiceProperty.builder()
                .name(name)
                .label(label)
                .propertyType(PropertyType.BOOLEAN)
                .category(category != null ? category : PropertyCategory.CORE)
                .defaultValue(defaultValue)
                .build();
    }

    /**
     * Add a select option
     */
    public void addSelectOption(String value, String label, String description) {
        ValidationRules.SelectOption option = ValidationRules.SelectOption.builder()
                .value(value)
                .label(label)
                .description(description)
                .disabled(false)
                .build();
        
        if (validationRules.getOptions() == null) {
            validationRules.setOptions(new ArrayList<>());
        }
        validationRules.getOptions().add(option);
    }

    /**
     * Remove a select option
     */
    public void removeSelectOption(String value) {
        if (validationRules.getOptions() != null) {
            validationRules.getOptions().removeIf(option -> option.getValue().equals(value));
        }
    }

    /**
     * Add conditional logic
     */
    public void addCondition(String propertyName, String operator, Object value, String action) {
        ConditionalLogic.Condition condition = ConditionalLogic.Condition.builder()
                .propertyName(propertyName)
                .operator(operator)
                .value(value)
                .build();
        
        conditionalLogic.setEnabled(true);
        conditionalLogic.setAction(action);
        conditionalLogic.getConditions().add(condition);
    }

    /**
     * Add translation
     */
    public void addTranslation(String language, String label, String description, 
                             String placeholder, String helpText) {
        PropertyMetadata.LocalizedContent content = PropertyMetadata.LocalizedContent.builder()
                .label(label)
                .description(description)
                .placeholder(placeholder)
                .helpText(helpText)
                .build();
        
        metadata.getTranslations().put(language, content);
    }

    /**
     * Check if property is valid for given value
     */
    public boolean isValidValue(Object value) {
        if (required && (value == null || (value instanceof String && ((String) value).trim().isEmpty()))) {
            return false;
        }
        
        if (value == null && !required) {
            return true;
        }
        
        switch (propertyType) {
            case TEXT:
            case TEXTAREA:
                return validateText(value.toString());
            case NUMBER:
            case CURRENCY:
                return validateNumber(value);
            case EMAIL:
                return validateEmail(value.toString());
            case PHONE:
                return validatePhone(value.toString());
            case SELECT:
                return validateSelect(value);
            case BOOLEAN:
                return value instanceof Boolean;
            default:
                return true; // Basic validation passed
        }
    }

    private boolean validateText(String text) {
        if (validationRules.getMinLength() != null && text.length() < validationRules.getMinLength()) {
            return false;
        }
        if (validationRules.getMaxLength() != null && text.length() > validationRules.getMaxLength()) {
            return false;
        }
        if (validationRules.getPattern() != null && !text.matches(validationRules.getPattern())) {
            return false;
        }
        return true;
    }

    private boolean validateNumber(Object value) {
        try {
            BigDecimal number = new BigDecimal(value.toString());
            if (validationRules.getMinValue() != null && number.compareTo(validationRules.getMinValue()) < 0) {
                return false;
            }
            if (validationRules.getMaxValue() != null && number.compareTo(validationRules.getMaxValue()) > 0) {
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean validateEmail(String email) {
        String emailPattern = "^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$";
        return email.matches(emailPattern);
    }

    private boolean validatePhone(String phone) {
        String phonePattern = "^[+]?[0-9]{10,15}$";
        return phone.replaceAll("\\s", "").matches(phonePattern);
    }

    private boolean validateSelect(Object value) {
        if (validationRules.getOptions() == null || validationRules.getOptions().isEmpty()) {
            return true;
        }
        
        String strValue = value.toString();
        boolean found = validationRules.getOptions().stream()
                .anyMatch(option -> option.getValue().equals(strValue));
        
        return found || validationRules.getAllowCustomValue();
    }

    /**
     * Increment usage count and update analytics
     */
    public void incrementUsage(String serviceType) {
        metadata.setUsageCount(metadata.getUsageCount() + 1);
        metadata.setLastUsed(java.time.Instant.now().toString());
        
        if (serviceType != null) {
            metadata.getUsageByService().merge(serviceType, 1L, Long::sum);
        }
    }

    /**
     * Clone this property with a new name
     */
    public ServiceProperty clone(String newName) {
        return ServiceProperty.builder()
                .name(newName)
                .label(this.label + " (Copy)")
                .propertyType(this.propertyType)
                .description(this.description)
                .required(this.required)
                .order(this.order)
                .category(this.category)
                .status(PropertyStatus.ACTIVE)
                .defaultValue(this.defaultValue)
                .typeConfig(new HashMap<>(this.typeConfig))
                .validationRules(this.validationRules) // Deep clone would be better
                .uiConfig(this.uiConfig) // Deep clone would be better
                .conditionalLogic(this.conditionalLogic) // Deep clone would be better
                .metadata(PropertyMetadata.builder()
                        .isTemplate(false)
                        .usageCount(0)
                        .tags(new ArrayList<>(this.metadata.getTags()))
                        .build())
                .build();
    }

    /**
     * Get property type configuration
     */
    public Map<String, Object> getTypeConfiguration() {
        Map<String, Object> config = new HashMap<>(typeConfig);
        
        // Add validation rules to config
        config.put("validationRules", validationRules);
        config.put("uiConfig", uiConfig);
        
        return config;
    }
}