package com.parinaama.platform.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.parinaama.entities.template.CustomField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * Custom field request DTO for create/update operations
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CustomFieldRequest {

    @NotBlank(message = "Field name is required")
    @Size(max = 100, message = "Field name cannot exceed 100 characters")
    private String fieldName;
    
    @NotBlank(message = "Field key is required")
    @Size(max = 100, message = "Field key cannot exceed 100 characters")
    private String fieldKey;
    
    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;
    
    @NotNull(message = "Field type is required")
    private CustomField.FieldType fieldType;
    
    // Basic settings
    private Boolean isRequired;
    private Integer displayOrder;
    
    @Size(max = 200, message = "Placeholder text cannot exceed 200 characters")
    private String placeholderText;
    
    @Size(max = 500, message = "Help text cannot exceed 500 characters")
    private String helpText;
    
    @Size(max = 200, message = "Default value cannot exceed 200 characters")
    private String defaultValue;
    
    // Validation settings
    private Integer minLength;
    private Integer maxLength;
    private Double minValue;
    private Double maxValue;
    
    @Size(max = 500, message = "Validation pattern cannot exceed 500 characters")
    private String validationPattern;
    
    @Size(max = 200, message = "Validation message cannot exceed 200 characters")
    private String validationMessage;
    
    // Options for selection fields
    @Valid
    private List<FieldOptionRequest> options;
    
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
}