package com.parinaama.platform.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Business template DTO for API responses
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BusinessTemplateDto {

    private UUID id;
    private String name;
    private String description;
    private String category;
    private String icon;
    private Boolean isActive;
    private Integer displayOrder;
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
    private List<CustomFieldDto> customFields;
    
    // Metadata
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
    
    // Computed fields
    private Integer totalCustomFields;
    private Integer requiredFieldsCount;
    private Boolean hasFileUploadFields;
}