package com.parinaama.platform.service.impl;

import com.parinaama.common.exception.BusinessException;
import com.parinaama.common.exception.NotFoundException;
import com.parinaama.common.response.PagedResponse;
import com.parinaama.entities.template.BusinessTemplate;
import com.parinaama.platform.dto.BusinessTemplateDto;
import com.parinaama.platform.dto.BusinessTemplateRequest;
import com.parinaama.platform.mapper.BusinessTemplateMapper;
import com.parinaama.platform.repository.BusinessTemplateRepository;
import com.parinaama.platform.service.BusinessTemplateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Business Template Service Implementation
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class BusinessTemplateServiceImpl implements BusinessTemplateService {

    private final BusinessTemplateRepository businessTemplateRepository;
    private final BusinessTemplateMapper businessTemplateMapper;

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<BusinessTemplateDto> getAllTemplates(
            String search, 
            String category, 
            Boolean isActive, 
            List<String> serviceTypes,
            String language,
            Pageable pageable) {
        
        log.debug("Searching templates with search: {}, category: {}, isActive: {}", 
                search, category, isActive);
        
        // Use advanced filtering query with search term
        Page<BusinessTemplate> templatesPage = businessTemplateRepository.findWithFilters(category, isActive, search, pageable);
        
        List<BusinessTemplateDto> templateDtos = templatesPage.getContent().stream()
                .map(template -> businessTemplateMapper.toDto(template, language))
                .collect(Collectors.toList());
        
        return PagedResponse.<BusinessTemplateDto>builder()
                .content(templateDtos)
                .page(templatesPage.getNumber())
                .size(templatesPage.getSize())
                .totalElements(templatesPage.getTotalElements())
                .totalPages(templatesPage.getTotalPages())
                .first(templatesPage.isFirst())
                .last(templatesPage.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public BusinessTemplateDto getTemplateById(UUID id, String language) {
        log.debug("Getting template by ID: {}", id);
        
        BusinessTemplate template = businessTemplateRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Business template not found with ID: " + id));
        
        return businessTemplateMapper.toDto(template, language);
    }

    @Override
    public BusinessTemplateDto createTemplate(BusinessTemplateRequest request) {
        log.info("Creating new business template: {}", request.getName());
        
        // Validate unique name
        if (businessTemplateRepository.existsByNameAndIsDeletedFalse(request.getName())) {
            throw new BusinessException("DUPLICATE_TEMPLATE_NAME", 
                "Business template with name '" + request.getName() + "' already exists");
        }
        
        BusinessTemplate template = businessTemplateMapper.toEntity(request);
        template.setIsActive(false); // New templates start as inactive
        
        BusinessTemplate savedTemplate = businessTemplateRepository.save(template);
        
        log.info("Created business template with ID: {}", savedTemplate.getId());
        return businessTemplateMapper.toDto(savedTemplate, "en");
    }

    @Override
    public BusinessTemplateDto updateTemplate(UUID id, BusinessTemplateRequest request) {
        log.info("Updating business template with ID: {}", id);
        
        BusinessTemplate existingTemplate = businessTemplateRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Business template not found with ID: " + id));
        
        // Validate unique name (exclude current template)
        if (!existingTemplate.getName().equals(request.getName()) && 
            businessTemplateRepository.existsByNameAndIsDeletedFalse(request.getName())) {
            throw new BusinessException("DUPLICATE_TEMPLATE_NAME", 
                "Business template with name '" + request.getName() + "' already exists");
        }
        
        // Update template fields
        businessTemplateMapper.updateEntity(existingTemplate, request);
        existingTemplate.setUpdatedAt(LocalDateTime.now());
        
        BusinessTemplate savedTemplate = businessTemplateRepository.save(existingTemplate);
        
        log.info("Updated business template with ID: {}", savedTemplate.getId());
        return businessTemplateMapper.toDto(savedTemplate, "en");
    }

    @Override
    public void deleteTemplate(UUID id) {
        log.info("Deleting business template with ID: {}", id);
        
        BusinessTemplate template = businessTemplateRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Business template not found with ID: " + id));
        
        // Check if template is being used by any enterprises
        // This would require checking EnterpriseRegistration entities
        // For now, we'll just perform soft delete
        
        template.setIsDeleted(true);
        template.setIsActive(false);
        template.setUpdatedAt(LocalDateTime.now());
        
        businessTemplateRepository.save(template);
        
        log.info("Deleted business template with ID: {}", id);
    }

    @Override
    public BusinessTemplateDto publishTemplate(UUID id) {
        log.info("Publishing business template with ID: {}", id);
        
        BusinessTemplate template = businessTemplateRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Business template not found with ID: " + id));
        
        // Validate template has required fields before publishing
        if (template.getCustomFields().isEmpty()) {
            throw new BusinessException("TEMPLATE_PUBLISH_VALIDATION_FAILED", 
                "Cannot publish template without custom fields");
        }
        
        template.setIsActive(true);
        template.setUpdatedAt(LocalDateTime.now());
        
        BusinessTemplate savedTemplate = businessTemplateRepository.save(template);
        
        log.info("Published business template with ID: {}", id);
        return businessTemplateMapper.toDto(savedTemplate, "en");
    }

    @Override
    public BusinessTemplateDto unpublishTemplate(UUID id) {
        log.info("Unpublishing business template with ID: {}", id);
        
        BusinessTemplate template = businessTemplateRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Business template not found with ID: " + id));
        
        template.setIsActive(false);
        template.setUpdatedAt(LocalDateTime.now());
        
        BusinessTemplate savedTemplate = businessTemplateRepository.save(template);
        
        log.info("Unpublished business template with ID: {}", id);
        return businessTemplateMapper.toDto(savedTemplate, "en");
    }

    @Override
    public BusinessTemplateDto cloneTemplate(UUID id, String newName) {
        log.info("Cloning business template with ID: {}", id);
        
        BusinessTemplate originalTemplate = businessTemplateRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Business template not found with ID: " + id));
        
        String cloneName = StringUtils.hasText(newName) ? newName : originalTemplate.getName() + " (Copy)";
        
        // Validate unique name for clone
        if (businessTemplateRepository.existsByNameAndIsDeletedFalse(cloneName)) {
            throw new BusinessException("DUPLICATE_TEMPLATE_NAME", 
                "Business template with name '" + cloneName + "' already exists");
        }
        
        BusinessTemplate clonedTemplate = businessTemplateMapper.cloneEntity(originalTemplate, cloneName);
        
        BusinessTemplate savedTemplate = businessTemplateRepository.save(clonedTemplate);
        
        log.info("Cloned business template with new ID: {}", savedTemplate.getId());
        return businessTemplateMapper.toDto(savedTemplate, "en");
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getTemplateCategories() {
        log.debug("Getting all template categories");
        
        return businessTemplateRepository.findDistinctCategories();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BusinessTemplateDto> getActiveTemplates(String category, List<String> serviceTypes, String language) {
        log.debug("Getting active templates for category: {}", category);
        
        List<BusinessTemplate> templates;
        
        if (StringUtils.hasText(category)) {
            templates = businessTemplateRepository.findByCategoryAndIsDeletedFalseAndIsActiveTrueOrderByDisplayOrderAsc(category);
        } else if (serviceTypes != null && !serviceTypes.isEmpty()) {
            // For multiple service types, we'll get the intersection of templates supporting any of them
            templates = businessTemplateRepository.findByIsDeletedFalseAndIsActiveTrueOrderByDisplayOrderAsc().stream()
                    .filter(template -> serviceTypes.stream().anyMatch(serviceType -> 
                            template.getSupportedServiceTypes().contains(serviceType)))
                    .collect(Collectors.toList());
        } else {
            templates = businessTemplateRepository.findByIsDeletedFalseAndIsActiveTrueOrderByDisplayOrderAsc();
        }
        
        return templates.stream()
                .map(template -> businessTemplateMapper.toDto(template, language))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getTemplateStatistics() {
        log.debug("Getting template statistics by category");
        return businessTemplateRepository.getTemplateStatisticsByCategory();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean supportsServiceType(UUID templateId, String serviceType) {
        log.debug("Checking if template {} supports service type: {}", templateId, serviceType);
        
        BusinessTemplate template = businessTemplateRepository.findByIdAndIsDeletedFalse(templateId)
                .orElseThrow(() -> new NotFoundException("Business template not found with ID: " + templateId));
        
        return template.getSupportedServiceTypes().contains(serviceType);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean requiresDocument(UUID templateId, String documentType) {
        log.debug("Checking if template {} requires document: {}", templateId, documentType);
        
        BusinessTemplate template = businessTemplateRepository.findByIdAndIsDeletedFalse(templateId)
                .orElseThrow(() -> new NotFoundException("Business template not found with ID: " + templateId));
        
        return template.getRequiredDocuments().contains(documentType);
    }

    @Override
    public void updateDisplayOrder(UUID templateId, Integer newOrder) {
        log.info("Updating display order for template {} to: {}", templateId, newOrder);
        
        BusinessTemplate template = businessTemplateRepository.findByIdAndIsDeletedFalse(templateId)
                .orElseThrow(() -> new NotFoundException("Business template not found with ID: " + templateId));
        
        template.setDisplayOrder(newOrder);
        template.setUpdatedAt(LocalDateTime.now());
        
        businessTemplateRepository.save(template);
        
        log.info("Updated display order for template: {}", templateId);
    }

    @Override
    public void bulkUpdateStatus(List<UUID> templateIds, Boolean isActive) {
        log.info("Bulk updating status for {} templates to: {}", templateIds.size(), isActive);
        
        for (UUID templateId : templateIds) {
            BusinessTemplate template = businessTemplateRepository.findByIdAndIsDeletedFalse(templateId)
                    .orElseThrow(() -> new NotFoundException("Business template not found with ID: " + templateId));
            
            template.setIsActive(isActive);
            template.setUpdatedAt(LocalDateTime.now());
            
            businessTemplateRepository.save(template);
        }
        
        log.info("Bulk status update completed for {} templates", templateIds.size());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BusinessTemplateDto> searchByName(String namePattern, String language) {
        log.debug("Searching templates by name pattern: {}", namePattern);
        
        List<BusinessTemplate> templates = businessTemplateRepository.findByNameContainingIgnoreCase(namePattern);
        
        return templates.stream()
                .map(template -> businessTemplateMapper.toDto(template, language))
                .collect(Collectors.toList());
    }
}