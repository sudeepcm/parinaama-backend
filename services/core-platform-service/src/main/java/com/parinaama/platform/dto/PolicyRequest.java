package com.parinaama.platform.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Policy request DTO for creating and updating policies
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PolicyRequest {

    @NotNull(message = "Policy type is required")
    private String policyType; // CANCELLATION or FULFILLMENT
    
    @NotBlank(message = "Policy name is required")
    @Size(max = 100, message = "Policy name cannot exceed 100 characters")
    private String name;
    
    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;
    
    @Builder.Default
    private Boolean enabled = true;
    
    @Size(max = 20, message = "Template version cannot exceed 20 characters")
    private String templateVersion;
    
    // Cancellation configuration (raw JSON object from request)
    private Object cancellation;
    
    // Fulfillment configuration (raw JSON object from request)
    private Object fulfillment;
}