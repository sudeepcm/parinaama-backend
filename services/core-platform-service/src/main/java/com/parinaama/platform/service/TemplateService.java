package com.parinaama.platform.service;

import com.parinaama.common.response.PagedResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Template Service Interface - Handles all Service Template entities
 * Matches AdminUI TemplateService API exactly
 */
public interface TemplateService {

    // ==================== SERVICE TEMPLATE METHODS ====================
    
    /**
     * Get all service templates with filters
     */
    PagedResponse<Map<String, Object>> getTemplates(
            String search, String status, String version, Pageable pageable);
    
    /**
     * Get service template by ID with full component data
     */
    Map<String, Object> getTemplate(UUID id);
    
    /**
     * Create new service template
     */
    Map<String, Object> createTemplate(Map<String, Object> templateData);
    
    /**
     * Update service template
     */
    Map<String, Object> updateTemplate(UUID id, Map<String, Object> templateData);
    
    /**
     * Delete service template
     */
    Map<String, Object> deleteTemplate(UUID id);
    
    /**
     * Clone service template
     */
    Map<String, Object> cloneTemplate(UUID id, String newName);

    // ==================== SERVICE PROPERTIES METHODS ====================
    
    /**
     * Get all service properties with filters
     */
    PagedResponse<Map<String, Object>> getServiceProperties(
            String search, String type, String category, Pageable pageable);
    
    /**
     * Get service property by ID
     */
    Map<String, Object> getServiceProperty(UUID id);
    
    /**
     * Create service property
     */
    Map<String, Object> createServiceProperty(Map<String, Object> propertyData);
    
    /**
     * Update service property
     */
    Map<String, Object> updateServiceProperty(UUID id, Map<String, Object> propertyData);
    
    /**
     * Delete service property
     */
    Map<String, Object> deleteServiceProperty(UUID id);
    
    /**
     * Get property templates by category
     */
    List<Map<String, Object>> getPropertyTemplates(String category);
    
    /**
     * Clone service property
     */
    Map<String, Object> cloneServiceProperty(UUID id, String newName);

    // ==================== DYNAMIC FIELDS METHODS ====================
    
    /**
     * Get all dynamic fields with filters
     */
    PagedResponse<Map<String, Object>> getDynamicFields(
            String search, String fieldType, String groupId, Boolean required, Pageable pageable);
    
    /**
     * Get dynamic field by ID
     */
    Map<String, Object> getDynamicField(UUID id);
    
    /**
     * Create dynamic field
     */
    Map<String, Object> createDynamicField(Map<String, Object> fieldData);
    
    /**
     * Update dynamic field
     */
    Map<String, Object> updateDynamicField(UUID id, Map<String, Object> fieldData);
    
    /**
     * Delete dynamic field
     */
    Map<String, Object> deleteDynamicField(UUID id);

    // ==================== BOOKING UNITS METHODS ====================
    
    /**
     * Get all booking units with filters
     */
    PagedResponse<Map<String, Object>> getBookingUnits(
            String search, String unitType, String status, Pageable pageable);
    
    /**
     * Get booking unit by ID
     */
    Map<String, Object> getBookingUnit(UUID id);
    
    /**
     * Create booking unit
     */
    Map<String, Object> createBookingUnit(Map<String, Object> unitData);
    
    /**
     * Update booking unit
     */
    Map<String, Object> updateBookingUnit(UUID id, Map<String, Object> unitData);
    
    /**
     * Delete booking unit
     */
    Map<String, Object> deleteBookingUnit(UUID id);

    // ==================== POLICIES METHODS ====================
    // NOTE: Policy methods are now handled by dedicated PolicyService
    // These methods are removed to avoid duplicate functionality

    // ==================== DOCUMENTS METHODS ====================
    
    /**
     * Get all document requirements with filters
     */
    PagedResponse<Map<String, Object>> getDocumentRequirements(
            String search, String documentType, Boolean required, String category, Pageable pageable);
    
    /**
     * Get document requirement by ID
     */
    Map<String, Object> getDocumentRequirement(UUID id);
    
    /**
     * Create document requirement
     */
    Map<String, Object> createDocumentRequirement(Map<String, Object> documentData);
    
    /**
     * Update document requirement
     */
    Map<String, Object> updateDocumentRequirement(UUID id, Map<String, Object> documentData);
    
    /**
     * Delete document requirement
     */
    Map<String, Object> deleteDocumentRequirement(UUID id);

    // ==================== CONSENT LETTERS METHODS ====================
    
    /**
     * Get all consent letter templates with filters
     */
    PagedResponse<Map<String, Object>> getConsentLetterTemplates(
            String search, String templateType, String language, String status, Pageable pageable);
    
    /**
     * Get consent letter template by ID
     */
    Map<String, Object> getConsentLetterTemplate(UUID id);
    
    /**
     * Create consent letter template
     */
    Map<String, Object> createConsentLetterTemplate(Map<String, Object> templateData);
    
    /**
     * Update consent letter template
     */
    Map<String, Object> updateConsentLetterTemplate(UUID id, Map<String, Object> templateData);
    
    /**
     * Delete consent letter template
     */
    Map<String, Object> deleteConsentLetterTemplate(UUID id);

    // ==================== UTILITY METHODS ====================
    
    /**
     * Get analytics for all templates
     */
    Map<String, Object> getTemplateAnalytics();
    
    /**
     * Get template statistics
     */
    Map<String, Object> getTemplateStatistics();
}