package com.parinaama.platform.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * Business template request DTO for create/update operations
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BusinessTemplateRequest {

    @NotBlank(message = "Template name is required")
    @Size(max = 100, message = "Template name cannot exceed 100 characters")
    private String name;
    
    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;
    
    @NotBlank(message = "Category is required")
    @Size(max = 50, message = "Category cannot exceed 50 characters")
    private String category;
    
    @Size(max = 50, message = "Icon cannot exceed 50 characters")
    private String icon;
    
    private Boolean isActive;
    private Integer displayOrder;
    
    @Size(max = 20, message = "Color scheme cannot exceed 20 characters")
    private String colorScheme;
    
    // Service configuration
    private List<String> supportedServiceTypes;
    private List<String> supportedServiceTemplates;
    
    // Banking requirements
    private Boolean requiresBankAccount;
    private Integer minBankAccounts;
    private Integer maxBankAccounts;
    
    // Document requirements
    private List<String> requiredDocuments;
    
    // Workflow configuration
    private String approvalWorkflowId;
    private Integer autoApproveThreshold;
    
    // Multi-language support
    private Map<String, String> nameTranslations;
    private Map<String, String> descriptionTranslations;
    
    // Custom fields
    @Valid
    private List<CustomFieldRequest> customFields;
}