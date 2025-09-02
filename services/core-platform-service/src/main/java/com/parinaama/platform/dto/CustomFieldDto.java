package com.parinaama.platform.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.parinaama.entities.template.CustomField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Custom field DTO for API responses
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CustomFieldDto {

    private UUID id;
    private String fieldName;
    private String fieldKey;
    private String description;
    private CustomField.FieldType fieldType;
    
    // Basic settings
    private Boolean isRequired;
    private Integer displayOrder;
    private String placeholderText;
    private String helpText;
    private String defaultValue;
    
    // Validation settings
    private Integer minLength;
    private Integer maxLength;
    private Double minValue;
    private Double maxValue;
    private String validationPattern;
    private String validationMessage;
    
    // Options for selection fields
    private List<FieldOptionDto> options;
    
    // File upload settings
    private List<String> allowedFileTypes;
    private Integer maxFileSizeMb;
    private Integer maxFiles;
    
    // Conditional visibility
    private String conditionalFieldKey;
    private String conditionalValue;
    private CustomField.ConditionalOperator conditionalOperator;
    
    // Multi-language support
    private Map<String, String> nameTranslations;
    private Map<String, String> helpTextTranslations;
    
    // Metadata
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
    
    // Computed fields
    private Boolean hasOptions;
    private Boolean isFileUploadField;
}