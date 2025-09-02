package com.parinaama.platform.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Field option DTO for dropdown, radio, checkbox fields
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FieldOptionDto {
    
    private String value;
    private String label;
    private Boolean isDefault;
    
    // Multi-language support
    private Map<String, String> labelTranslations;
}