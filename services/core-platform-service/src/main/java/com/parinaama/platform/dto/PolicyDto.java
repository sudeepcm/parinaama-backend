package com.parinaama.platform.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Policy DTO for API responses
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PolicyDto {

    private UUID id;
    private String type;
    private String name;
    private String description;
    private Boolean enabled;
    private String templateVersion;
    
    // Cancellation configuration (as JSON object)
    private Object cancellation;
    
    // Fulfillment configuration (as JSON object)  
    private Object fulfillment;
    
    // Metadata
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
    
    // Summary fields for list views
    private Integer rulesCount;
    private Integer noShowRefund;
    private Integer processingDays;
    private Boolean requiresConfirmation;
    private Integer autoCompleteHours;
    private String paymentRelease;
    private Boolean qualityAssurance;
}