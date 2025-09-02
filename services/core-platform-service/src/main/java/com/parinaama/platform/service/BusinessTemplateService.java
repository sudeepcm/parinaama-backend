package com.parinaama.platform.service;

import com.parinaama.common.response.PagedResponse;
import com.parinaama.platform.dto.BusinessTemplateDto;
import com.parinaama.platform.dto.BusinessTemplateRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

/**
 * Business Template Service Interface
 */
public interface BusinessTemplateService {

    /**
     * Get all business templates with filtering and pagination
     */
    PagedResponse<BusinessTemplateDto> getAllTemplates(
            String search, 
            String category, 
            Boolean isActive, 
            List<String> serviceTypes,
            String language,
            Pageable pageable);

    /**
     * Get business template by ID
     */
    BusinessTemplateDto getTemplateById(UUID id, String language);

    /**
     * Create new business template
     */
    BusinessTemplateDto createTemplate(BusinessTemplateRequest request);

    /**
     * Update existing business template
     */
    BusinessTemplateDto updateTemplate(UUID id, BusinessTemplateRequest request);

    /**
     * Delete business template (soft delete)
     */
    void deleteTemplate(UUID id);

    /**
     * Publish business template (make active)
     */
    BusinessTemplateDto publishTemplate(UUID id);

    /**
     * Unpublish business template (make inactive)
     */
    BusinessTemplateDto unpublishTemplate(UUID id);

    /**
     * Clone business template
     */
    BusinessTemplateDto cloneTemplate(UUID id, String newName);

    /**
     * Get all template categories
     */
    List<String> getTemplateCategories();

    /**
     * Get active templates for public use
     */
    List<BusinessTemplateDto> getActiveTemplates(String category, List<String> serviceTypes, String language);

    /**
     * Get template statistics by category
     */
    List<Object[]> getTemplateStatistics();

    /**
     * Check if template supports specific service type
     */
    boolean supportsServiceType(UUID templateId, String serviceType);

    /**
     * Check if template requires specific document
     */
    boolean requiresDocument(UUID templateId, String documentType);

    /**
     * Update template display order
     */
    void updateDisplayOrder(UUID templateId, Integer newOrder);

    /**
     * Bulk update template status
     */
    void bulkUpdateStatus(List<UUID> templateIds, Boolean isActive);

    /**
     * Search templates by name pattern
     */
    List<BusinessTemplateDto> searchByName(String namePattern, String language);
}