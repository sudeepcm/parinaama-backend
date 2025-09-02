package com.parinaama.platform.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Map;

/**
 * Field option request DTO for dropdown, radio, checkbox fields
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FieldOptionRequest {
    
    @NotBlank(message = "Option value is required")
    @Size(max = 100, message = "Option value cannot exceed 100 characters")
    private String value;
    
    @NotBlank(message = "Option label is required")
    @Size(max = 200, message = "Option label cannot exceed 200 characters")
    private String label;
    
    private Boolean isDefault;
    
    // Multi-language support
    private Map<String, String> labelTranslations;
}