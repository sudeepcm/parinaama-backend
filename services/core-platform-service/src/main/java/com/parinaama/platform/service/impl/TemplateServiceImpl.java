package com.parinaama.platform.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.parinaama.common.exception.BusinessException;
import com.parinaama.common.exception.NotFoundException;
import com.parinaama.common.response.PagedResponse;
import com.parinaama.entities.servicetemplate.*;
import com.parinaama.platform.repository.*;
import com.parinaama.platform.service.TemplateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Template Service Implementation - Complete implementation of all 38 template service methods
 * Handles all Service Template entities with proper error handling and transaction management
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TemplateServiceImpl implements TemplateService {

    private final ServiceTemplateRepository serviceTemplateRepository;
    private final ServicePropertyRepository servicePropertyRepository;
    private final DynamicFieldRepository dynamicFieldRepository;
    private final BookingUnitRepository bookingUnitRepository;
    private final PolicyRepository policyRepository;
    private final DocumentRequiredRepository documentRequiredRepository;
    private final ConsentLetterTemplateRepository consentLetterTemplateRepository;
    
    private final ObjectMapper objectMapper;

    // ==================== SERVICE TEMPLATE METHODS ====================

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<Map<String, Object>> getTemplates(String search, String status, String version, Pageable pageable) {
        log.debug("Getting templates with search: {}, status: {}, version: {}", search, status, version);
        
        Page<ServiceTemplate> templatesPage = serviceTemplateRepository.findTemplatesWithFilters(search, status, version, pageable);
        
        List<Map<String, Object>> templateMaps = templatesPage.getContent().stream()
                .map(this::convertServiceTemplateToMap)
                .collect(Collectors.toList());
        
        return PagedResponse.<Map<String, Object>>builder()
                .content(templateMaps)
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
    public Map<String, Object> getTemplate(UUID id) {
        log.debug("Getting template by ID: {}", id);
        
        ServiceTemplate template = serviceTemplateRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Service template not found with ID: " + id));
        
        return convertServiceTemplateToMap(template);
    }

    @Override
    public Map<String, Object> createTemplate(Map<String, Object> templateData) {
        log.info("Creating new service template");
        
        String name = (String) templateData.get("name");
        if (!StringUtils.hasText(name)) {
            throw new BusinessException("INVALID_INPUT", "Template name is required");
        }
        
        if (serviceTemplateRepository.existsByNameAndIsDeletedFalse(name)) {
            throw new BusinessException("DUPLICATE_TEMPLATE_NAME", 
                "Service template with name '" + name + "' already exists");
        }
        
        ServiceTemplate template = convertMapToServiceTemplate(templateData);
        template.setStatus(ServiceTemplate.TemplateStatus.DRAFT);
        
        ServiceTemplate savedTemplate = serviceTemplateRepository.save(template);
        
        log.info("Created service template with ID: {}", savedTemplate.getId());
        return convertServiceTemplateToMap(savedTemplate);
    }

    @Override
    public Map<String, Object> updateTemplate(UUID id, Map<String, Object> templateData) {
        log.info("Updating service template with ID: {}", id);
        
        ServiceTemplate existingTemplate = serviceTemplateRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Service template not found with ID: " + id));
        
        String name = (String) templateData.get("name");
        if (StringUtils.hasText(name) && !existingTemplate.getName().equals(name) && 
            serviceTemplateRepository.existsByNameAndIsDeletedFalse(name)) {
            throw new BusinessException("DUPLICATE_TEMPLATE_NAME", 
                "Service template with name '" + name + "' already exists");
        }
        
        updateServiceTemplateFromMap(existingTemplate, templateData);
        existingTemplate.setUpdatedAt(LocalDateTime.now());
        
        ServiceTemplate savedTemplate = serviceTemplateRepository.save(existingTemplate);
        
        log.info("Updated service template with ID: {}", savedTemplate.getId());
        return convertServiceTemplateToMap(savedTemplate);
    }

    @Override
    public Map<String, Object> deleteTemplate(UUID id) {
        log.info("Deleting service template with ID: {}", id);
        
        ServiceTemplate template = serviceTemplateRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Service template not found with ID: " + id));
        
        template.setIsDeleted(true);
        template.setStatus(ServiceTemplate.TemplateStatus.ARCHIVED);
        template.setUpdatedAt(LocalDateTime.now());
        
        serviceTemplateRepository.save(template);
        
        log.info("Deleted service template with ID: {}", id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Template deleted successfully");
        result.put("templateId", id);
        return result;
    }

    @Override
    public Map<String, Object> cloneTemplate(UUID id, String newName) {
        log.info("Cloning service template with ID: {}", id);
        
        ServiceTemplate originalTemplate = serviceTemplateRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Service template not found with ID: " + id));
        
        String cloneName = StringUtils.hasText(newName) ? newName : originalTemplate.getName() + " (Copy)";
        
        if (serviceTemplateRepository.existsByNameAndIsDeletedFalse(cloneName)) {
            throw new BusinessException("DUPLICATE_TEMPLATE_NAME", 
                "Service template with name '" + cloneName + "' already exists");
        }
        
        ServiceTemplate clonedTemplate = cloneServiceTemplate(originalTemplate, cloneName);
        ServiceTemplate savedTemplate = serviceTemplateRepository.save(clonedTemplate);
        
        log.info("Cloned service template with new ID: {}", savedTemplate.getId());
        return convertServiceTemplateToMap(savedTemplate);
    }

    // ==================== SERVICE PROPERTIES METHODS ====================

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<Map<String, Object>> getServiceProperties(String search, String type, String category, Pageable pageable) {
        log.debug("Getting service properties with search: {}, type: {}, category: {}", search, type, category);
        
        Page<ServiceProperty> propertiesPage = servicePropertyRepository.findPropertiesWithFilters(search, type, category, null, null, pageable);
        
        List<Map<String, Object>> propertyMaps = propertiesPage.getContent().stream()
                .map(this::convertServicePropertyToMap)
                .collect(Collectors.toList());
        
        return PagedResponse.<Map<String, Object>>builder()
                .content(propertyMaps)
                .page(propertiesPage.getNumber())
                .size(propertiesPage.getSize())
                .totalElements(propertiesPage.getTotalElements())
                .totalPages(propertiesPage.getTotalPages())
                .first(propertiesPage.isFirst())
                .last(propertiesPage.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getServiceProperty(UUID id) {
        log.debug("Getting service property by ID: {}", id);
        
        ServiceProperty property = servicePropertyRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Service property not found with ID: " + id));
        
        return convertServicePropertyToMap(property);
    }

    @Override
    public Map<String, Object> createServiceProperty(Map<String, Object> propertyData) {
        log.info("Creating new service property");
        
        String name = (String) propertyData.get("name");
        if (!StringUtils.hasText(name)) {
            throw new BusinessException("INVALID_INPUT", "Property name is required");
        }
        
        if (servicePropertyRepository.existsByNameAndIsDeletedFalse(name)) {
            throw new BusinessException("DUPLICATE_PROPERTY_NAME", 
                "Service property with name '" + name + "' already exists");
        }
        
        ServiceProperty property = convertMapToServiceProperty(propertyData);
        ServiceProperty savedProperty = servicePropertyRepository.save(property);
        
        log.info("Created service property with ID: {}", savedProperty.getId());
        return convertServicePropertyToMap(savedProperty);
    }

    @Override
    public Map<String, Object> updateServiceProperty(UUID id, Map<String, Object> propertyData) {
        log.info("Updating service property with ID: {}", id);
        
        ServiceProperty existingProperty = servicePropertyRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Service property not found with ID: " + id));
        
        String name = (String) propertyData.get("name");
        if (StringUtils.hasText(name) && !existingProperty.getName().equals(name) && 
            servicePropertyRepository.existsByNameAndIsDeletedFalse(name)) {
            throw new BusinessException("DUPLICATE_PROPERTY_NAME", 
                "Service property with name '" + name + "' already exists");
        }
        
        updateServicePropertyFromMap(existingProperty, propertyData);
        existingProperty.setUpdatedAt(LocalDateTime.now());
        
        ServiceProperty savedProperty = servicePropertyRepository.save(existingProperty);
        
        log.info("Updated service property with ID: {}", savedProperty.getId());
        return convertServicePropertyToMap(savedProperty);
    }

    @Override
    public Map<String, Object> deleteServiceProperty(UUID id) {
        log.info("Deleting service property with ID: {}", id);
        
        ServiceProperty property = servicePropertyRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Service property not found with ID: " + id));
        
        property.setIsDeleted(true);
        property.setUpdatedAt(LocalDateTime.now());
        
        servicePropertyRepository.save(property);
        
        log.info("Deleted service property with ID: {}", id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Property deleted successfully");
        result.put("propertyId", id);
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getPropertyTemplates(String category) {
        log.debug("Getting property templates for category: {}", category);
        
        List<ServiceProperty> properties = servicePropertyRepository.findTemplateProperties();
        
        return properties.stream()
                .map(this::convertServicePropertyToMap)
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> cloneServiceProperty(UUID id, String newName) {
        log.info("Cloning service property with ID: {}", id);
        
        ServiceProperty originalProperty = servicePropertyRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Service property not found with ID: " + id));
        
        String cloneName = StringUtils.hasText(newName) ? newName : originalProperty.getName() + " (Copy)";
        
        if (servicePropertyRepository.existsByNameAndIsDeletedFalse(cloneName)) {
            throw new BusinessException("DUPLICATE_PROPERTY_NAME", 
                "Service property with name '" + cloneName + "' already exists");
        }
        
        ServiceProperty clonedProperty = cloneServiceProperty(originalProperty, cloneName);
        ServiceProperty savedProperty = servicePropertyRepository.save(clonedProperty);
        
        log.info("Cloned service property with new ID: {}", savedProperty.getId());
        return convertServicePropertyToMap(savedProperty);
    }

    // ==================== DYNAMIC FIELDS METHODS ====================

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<Map<String, Object>> getDynamicFields(String search, String fieldType, String groupId, Boolean required, Pageable pageable) {
        log.debug("Getting dynamic fields with search: {}, fieldType: {}, groupId: {}, required: {}", search, fieldType, groupId, required);
        
        Page<DynamicField> fieldsPage = dynamicFieldRepository.findFieldsWithFilters(search, fieldType, groupId, required, pageable);
        
        List<Map<String, Object>> fieldMaps = fieldsPage.getContent().stream()
                .map(this::convertDynamicFieldToMap)
                .collect(Collectors.toList());
        
        return PagedResponse.<Map<String, Object>>builder()
                .content(fieldMaps)
                .page(fieldsPage.getNumber())
                .size(fieldsPage.getSize())
                .totalElements(fieldsPage.getTotalElements())
                .totalPages(fieldsPage.getTotalPages())
                .first(fieldsPage.isFirst())
                .last(fieldsPage.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getDynamicField(UUID id) {
        log.debug("Getting dynamic field by ID: {}", id);
        
        DynamicField field = dynamicFieldRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Dynamic field not found with ID: " + id));
        
        return convertDynamicFieldToMap(field);
    }

    @Override
    public Map<String, Object> createDynamicField(Map<String, Object> fieldData) {
        log.info("Creating new dynamic field");
        
        // Handle both "name" and "fieldName" from frontend for validation
        String name = (String) fieldData.get("name");
        if (!StringUtils.hasText(name)) {
            name = (String) fieldData.get("fieldName");  // Try frontend field name
        }
        if (!StringUtils.hasText(name)) {
            throw new BusinessException("INVALID_INPUT", "Field name is required (provide 'name' or 'fieldName')");
        }
        
        if (dynamicFieldRepository.existsByNameAndIsDeletedFalse(name)) {
            throw new BusinessException("DUPLICATE_FIELD_NAME", 
                "Dynamic field with name '" + name + "' already exists");
        }
        
        DynamicField field = convertMapToDynamicField(fieldData);
        DynamicField savedField = dynamicFieldRepository.save(field);
        
        log.info("Created dynamic field with ID: {}", savedField.getId());
        return convertDynamicFieldToMap(savedField);
    }

    @Override
    public Map<String, Object> updateDynamicField(UUID id, Map<String, Object> fieldData) {
        log.info("Updating dynamic field with ID: {}", id);
        
        DynamicField existingField = dynamicFieldRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Dynamic field not found with ID: " + id));
        
        // Handle both "name" and "fieldName" from frontend for validation
        String name = (String) fieldData.get("name");
        if (!StringUtils.hasText(name)) {
            name = (String) fieldData.get("fieldName");  // Try frontend field name
        }
        if (StringUtils.hasText(name) && !existingField.getName().equals(name) && 
            dynamicFieldRepository.existsByNameAndIsDeletedFalse(name)) {
            throw new BusinessException("DUPLICATE_FIELD_NAME", 
                "Dynamic field with name '" + name + "' already exists");
        }
        
        updateDynamicFieldFromMap(existingField, fieldData);
        existingField.setUpdatedAt(LocalDateTime.now());
        
        DynamicField savedField = dynamicFieldRepository.save(existingField);
        
        log.info("Updated dynamic field with ID: {}", savedField.getId());
        return convertDynamicFieldToMap(savedField);
    }

    @Override
    public Map<String, Object> deleteDynamicField(UUID id) {
        log.info("Deleting dynamic field with ID: {}", id);
        
        DynamicField field = dynamicFieldRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Dynamic field not found with ID: " + id));
        
        field.setIsDeleted(true);
        field.setUpdatedAt(LocalDateTime.now());
        
        dynamicFieldRepository.save(field);
        
        log.info("Deleted dynamic field with ID: {}", id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Field deleted successfully");
        result.put("fieldId", id);
        return result;
    }

    // ==================== BOOKING UNITS METHODS ====================

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<Map<String, Object>> getBookingUnits(String search, String unitType, String status, Pageable pageable) {
        log.debug("Getting booking units with search: {}, unitType: {}, status: {}", search, unitType, status);
        
        Page<BookingUnit> unitsPage = bookingUnitRepository.findUnitsWithFilters(search, unitType, status, pageable);
        
        List<Map<String, Object>> unitMaps = unitsPage.getContent().stream()
                .map(this::convertBookingUnitToMap)
                .collect(Collectors.toList());
        
        return PagedResponse.<Map<String, Object>>builder()
                .content(unitMaps)
                .page(unitsPage.getNumber())
                .size(unitsPage.getSize())
                .totalElements(unitsPage.getTotalElements())
                .totalPages(unitsPage.getTotalPages())
                .first(unitsPage.isFirst())
                .last(unitsPage.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getBookingUnit(UUID id) {
        log.debug("Getting booking unit by ID: {}", id);
        
        BookingUnit unit = bookingUnitRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Booking unit not found with ID: " + id));
        
        return convertBookingUnitToMap(unit);
    }

    @Override
    public Map<String, Object> createBookingUnit(Map<String, Object> unitData) {
        log.info("Creating new booking unit");
        
        String name = (String) unitData.get("name");
        if (!StringUtils.hasText(name)) {
            throw new BusinessException("INVALID_INPUT", "Unit name is required");
        }
        
        if (bookingUnitRepository.existsByNameAndIsDeletedFalse(name)) {
            throw new BusinessException("DUPLICATE_UNIT_NAME", 
                "Booking unit with name '" + name + "' already exists");
        }
        
        BookingUnit unit = convertMapToBookingUnit(unitData);
        BookingUnit savedUnit = bookingUnitRepository.save(unit);
        
        log.info("Created booking unit with ID: {}", savedUnit.getId());
        return convertBookingUnitToMap(savedUnit);
    }

    @Override
    public Map<String, Object> updateBookingUnit(UUID id, Map<String, Object> unitData) {
        log.info("Updating booking unit with ID: {}", id);
        
        BookingUnit existingUnit = bookingUnitRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Booking unit not found with ID: " + id));
        
        String name = (String) unitData.get("name");
        if (StringUtils.hasText(name) && !existingUnit.getName().equals(name) && 
            bookingUnitRepository.existsByNameAndIsDeletedFalse(name)) {
            throw new BusinessException("DUPLICATE_UNIT_NAME", 
                "Booking unit with name '" + name + "' already exists");
        }
        
        updateBookingUnitFromMap(existingUnit, unitData);
        existingUnit.setUpdatedAt(LocalDateTime.now());
        
        BookingUnit savedUnit = bookingUnitRepository.save(existingUnit);
        
        log.info("Updated booking unit with ID: {}", savedUnit.getId());
        return convertBookingUnitToMap(savedUnit);
    }

    @Override
    public Map<String, Object> deleteBookingUnit(UUID id) {
        log.info("Deleting booking unit with ID: {}", id);
        
        BookingUnit unit = bookingUnitRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Booking unit not found with ID: " + id));
        
        unit.setIsDeleted(true);
        unit.setUpdatedAt(LocalDateTime.now());
        
        bookingUnitRepository.save(unit);
        
        log.info("Deleted booking unit with ID: {}", id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Unit deleted successfully");
        result.put("unitId", id);
        return result;
    }

    // ==================== POLICIES METHODS ====================
    // NOTE: Policy methods are now handled by dedicated PolicyService
    // These methods are removed to avoid duplicate functionality and endpoint conflicts

    // ==================== DOCUMENTS METHODS ====================

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<Map<String, Object>> getDocumentRequirements(String search, String documentType, Boolean required, String category, Pageable pageable) {
        log.debug("Getting document requirements with search: {}, documentType: {}, required: {}, category: {}", search, documentType, required, category);
        
        Page<DocumentRequired> documentsPage = documentRequiredRepository.findDocumentsWithFilters(search, documentType, required, category, pageable);
        
        List<Map<String, Object>> documentMaps = documentsPage.getContent().stream()
                .map(this::convertDocumentRequiredToMap)
                .collect(Collectors.toList());
        
        return PagedResponse.<Map<String, Object>>builder()
                .content(documentMaps)
                .page(documentsPage.getNumber())
                .size(documentsPage.getSize())
                .totalElements(documentsPage.getTotalElements())
                .totalPages(documentsPage.getTotalPages())
                .first(documentsPage.isFirst())
                .last(documentsPage.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getDocumentRequirement(UUID id) {
        log.debug("Getting document requirement by ID: {}", id);
        
        DocumentRequired document = documentRequiredRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Document requirement not found with ID: " + id));
        
        return convertDocumentRequiredToMap(document);
    }

    @Override
    public Map<String, Object> createDocumentRequirement(Map<String, Object> documentData) {
        log.info("Creating new document requirement");
        
        String name = (String) documentData.get("name");
        if (!StringUtils.hasText(name)) {
            throw new BusinessException("INVALID_INPUT", "Document name is required");
        }
        
        if (documentRequiredRepository.existsByNameAndIsDeletedFalse(name)) {
            throw new BusinessException("DUPLICATE_DOCUMENT_NAME", 
                "Document requirement with name '" + name + "' already exists");
        }
        
        DocumentRequired document = convertMapToDocumentRequired(documentData);
        DocumentRequired savedDocument = documentRequiredRepository.save(document);
        
        log.info("Created document requirement with ID: {}", savedDocument.getId());
        return convertDocumentRequiredToMap(savedDocument);
    }

    @Override
    public Map<String, Object> updateDocumentRequirement(UUID id, Map<String, Object> documentData) {
        log.info("Updating document requirement with ID: {}", id);
        
        DocumentRequired existingDocument = documentRequiredRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Document requirement not found with ID: " + id));
        
        String name = (String) documentData.get("name");
        if (StringUtils.hasText(name) && !existingDocument.getName().equals(name) && 
            documentRequiredRepository.existsByNameAndIsDeletedFalse(name)) {
            throw new BusinessException("DUPLICATE_DOCUMENT_NAME", 
                "Document requirement with name '" + name + "' already exists");
        }
        
        updateDocumentRequiredFromMap(existingDocument, documentData);
        existingDocument.setUpdatedAt(LocalDateTime.now());
        
        DocumentRequired savedDocument = documentRequiredRepository.save(existingDocument);
        
        log.info("Updated document requirement with ID: {}", savedDocument.getId());
        return convertDocumentRequiredToMap(savedDocument);
    }

    @Override
    public Map<String, Object> deleteDocumentRequirement(UUID id) {
        log.info("Deleting document requirement with ID: {}", id);
        
        DocumentRequired document = documentRequiredRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Document requirement not found with ID: " + id));
        
        document.setIsDeleted(true);
        document.setUpdatedAt(LocalDateTime.now());
        
        documentRequiredRepository.save(document);
        
        log.info("Deleted document requirement with ID: {}", id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Document requirement deleted successfully");
        result.put("documentId", id);
        return result;
    }

    // ==================== CONSENT LETTERS METHODS ====================

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<Map<String, Object>> getConsentLetterTemplates(String search, String templateType, String language, String status, Pageable pageable) {
        log.debug("Getting consent letter templates with search: {}, templateType: {}, language: {}, status: {}", search, templateType, language, status);
        
        Page<ConsentLetterTemplate> templatesPage = consentLetterTemplateRepository.findTemplatesWithFilters(search, templateType, language, status, pageable);
        
        List<Map<String, Object>> templateMaps = templatesPage.getContent().stream()
                .map(this::convertConsentLetterTemplateToMap)
                .collect(Collectors.toList());
        
        return PagedResponse.<Map<String, Object>>builder()
                .content(templateMaps)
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
    public Map<String, Object> getConsentLetterTemplate(UUID id) {
        log.debug("Getting consent letter template by ID: {}", id);
        
        ConsentLetterTemplate template = consentLetterTemplateRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Consent letter template not found with ID: " + id));
        
        return convertConsentLetterTemplateToMap(template);
    }

    @Override
    public Map<String, Object> createConsentLetterTemplate(Map<String, Object> templateData) {
        log.info("Creating new consent letter template");
        
        String name = (String) templateData.get("name");
        if (!StringUtils.hasText(name)) {
            throw new BusinessException("INVALID_INPUT", "Template name is required");
        }
        
        if (consentLetterTemplateRepository.existsByNameAndIsDeletedFalse(name)) {
            throw new BusinessException("DUPLICATE_TEMPLATE_NAME", 
                "Consent letter template with name '" + name + "' already exists");
        }
        
        ConsentLetterTemplate template = convertMapToConsentLetterTemplate(templateData);
        ConsentLetterTemplate savedTemplate = consentLetterTemplateRepository.save(template);
        
        log.info("Created consent letter template with ID: {}", savedTemplate.getId());
        return convertConsentLetterTemplateToMap(savedTemplate);
    }

    @Override
    public Map<String, Object> updateConsentLetterTemplate(UUID id, Map<String, Object> templateData) {
        log.info("Updating consent letter template with ID: {}", id);
        
        ConsentLetterTemplate existingTemplate = consentLetterTemplateRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Consent letter template not found with ID: " + id));
        
        String name = (String) templateData.get("name");
        if (StringUtils.hasText(name) && !existingTemplate.getName().equals(name) && 
            consentLetterTemplateRepository.existsByNameAndIsDeletedFalse(name)) {
            throw new BusinessException("DUPLICATE_TEMPLATE_NAME", 
                "Consent letter template with name '" + name + "' already exists");
        }
        
        updateConsentLetterTemplateFromMap(existingTemplate, templateData);
        existingTemplate.setUpdatedAt(LocalDateTime.now());
        
        ConsentLetterTemplate savedTemplate = consentLetterTemplateRepository.save(existingTemplate);
        
        log.info("Updated consent letter template with ID: {}", savedTemplate.getId());
        return convertConsentLetterTemplateToMap(savedTemplate);
    }

    @Override
    public Map<String, Object> deleteConsentLetterTemplate(UUID id) {
        log.info("Deleting consent letter template with ID: {}", id);
        
        ConsentLetterTemplate template = consentLetterTemplateRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Consent letter template not found with ID: " + id));
        
        template.setIsDeleted(true);
        template.setUpdatedAt(LocalDateTime.now());
        
        consentLetterTemplateRepository.save(template);
        
        log.info("Deleted consent letter template with ID: {}", id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Consent letter template deleted successfully");
        result.put("templateId", id);
        return result;
    }

    // ==================== UTILITY METHODS ====================

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getTemplateAnalytics() {
        log.debug("Getting template analytics");
        
        Object[] serviceTemplateStats = serviceTemplateRepository.getTemplateAnalytics();
        Object[] policyStats = policyRepository.getPolicyStatistics();
        Object[] documentStats = documentRequiredRepository.getDocumentStatistics();
        
        Map<String, Object> analytics = new HashMap<>();
        
        // Service Templates
        if (serviceTemplateStats != null && serviceTemplateStats.length >= 4) {
            analytics.put("serviceTemplates", Map.of(
                "total", serviceTemplateStats[0],
                "active", serviceTemplateStats[1],
                "draft", serviceTemplateStats[2],
                "archived", serviceTemplateStats[3]
            ));
        }
        
        // Policies
        if (policyStats != null && policyStats.length >= 4) {
            analytics.put("policies", Map.of(
                "total", policyStats[0],
                "enabled", policyStats[1],
                "cancellation", policyStats[2],
                "fulfillment", policyStats[3]
            ));
        }
        
        // Documents
        if (documentStats != null && documentStats.length >= 6) {
            analytics.put("documents", Map.of(
                "total", documentStats[0],
                "required", documentStats[1],
                "identity", documentStats[2],
                "address", documentStats[3],
                "business", documentStats[4],
                "financial", documentStats[5]
            ));
        }
        
        // Additional counts
        analytics.put("dynamicFields", dynamicFieldRepository.count());
        analytics.put("bookingUnits", bookingUnitRepository.count());
        analytics.put("serviceProperties", servicePropertyRepository.count());
        analytics.put("consentLetterTemplates", consentLetterTemplateRepository.count());
        
        return analytics;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getTemplateStatistics() {
        log.debug("Getting template statistics");
        
        Map<String, Object> statistics = new HashMap<>();
        
        // Service Template counts by status
        for (ServiceTemplate.TemplateStatus status : ServiceTemplate.TemplateStatus.values()) {
            long count = serviceTemplateRepository.countByStatus(status);
            statistics.put("serviceTemplates_" + status.name().toLowerCase(), count);
        }
        
        // Dynamic fields count by type
        statistics.put("dynamicFields_file", dynamicFieldRepository.findFileUploadFields().size());
        statistics.put("dynamicFields_required", dynamicFieldRepository.findByRequiredTrueAndIsDeletedFalseOrderByOrderAsc().size());
        
        // Booking units count by type
        List<String> unitTypes = bookingUnitRepository.findDistinctUnitTypes();
        for (String unitType : unitTypes) {
            long count = bookingUnitRepository.countByUnitType(unitType);
            statistics.put("bookingUnits_" + unitType.toLowerCase(), count);
        }
        
        // Service properties count by category
        List<String> categories = servicePropertyRepository.findDistinctCategories();
        for (String category : categories) {
            long count = servicePropertyRepository.countByCategory(category);
            statistics.put("serviceProperties_" + category.toLowerCase(), count);
        }
        
        // Consent letter templates count by language
        List<String> languages = consentLetterTemplateRepository.findDistinctLanguages();
        for (String language : languages) {
            long count = consentLetterTemplateRepository.countByLanguage(language);
            statistics.put("consentLetterTemplates_" + language.toLowerCase(), count);
        }
        
        return statistics;
    }

    // ==================== HELPER CONVERSION METHODS ====================

    private Map<String, Object> convertServiceTemplateToMap(ServiceTemplate template) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", template.getId());
        map.put("name", template.getName());
        map.put("description", template.getDescription());
        map.put("templateVersion", template.getTemplateVersion());
        map.put("status", template.getStatus().name());
        map.put("fieldConfiguration", template.getFieldConfiguration());
        map.put("bookingUnits", template.getBookingUnits());
        map.put("cancellationPolicy", template.getCancellationPolicy());
        map.put("fulfillmentPolicy", template.getFulfillmentPolicy());
        map.put("documentRequirements", template.getDocumentRequirements());
        map.put("consentLetterTemplate", template.getConsentLetterTemplate());
        map.put("serviceProperties", template.getServiceProperties());
        map.put("configuration", template.getConfiguration());
        map.put("analytics", template.getAnalytics());
        map.put("metadata", template.getMetadata());
        map.put("validationRules", template.getValidationRules());
        map.put("createdAt", template.getCreatedAt());
        map.put("updatedAt", template.getUpdatedAt());
        map.put("isDeleted", template.getIsDeleted());
        map.put("componentCount", template.getComponentCount());
        map.put("isReadyForDeployment", template.isReadyForDeployment());
        return map;
    }

    private ServiceTemplate convertMapToServiceTemplate(Map<String, Object> data) {
        ServiceTemplate.ServiceTemplateBuilder builder = ServiceTemplate.builder();
        
        if (data.get("name") != null) builder.name((String) data.get("name"));
        if (data.get("description") != null) builder.description((String) data.get("description"));
        if (data.get("templateVersion") != null) builder.templateVersion((String) data.get("templateVersion"));
        if (data.get("status") != null) {
            builder.status(ServiceTemplate.TemplateStatus.valueOf((String) data.get("status")));
        }
        
        // Handle complex objects with proper conversion
        if (data.get("fieldConfiguration") != null) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> fieldConfigList = (List<Map<String, Object>>) data.get("fieldConfiguration");
            List<ServiceTemplate.FieldConfiguration> fieldConfigs = fieldConfigList.stream()
                    .map(this::convertMapToFieldConfiguration)
                    .collect(Collectors.toList());
            builder.fieldConfiguration(fieldConfigs);
        }
        
        if (data.get("bookingUnits") != null) {
            @SuppressWarnings("unchecked")
            List<String> bookingUnits = (List<String>) data.get("bookingUnits");
            builder.bookingUnits(bookingUnits);
        }
        
        if (data.get("cancellationPolicy") != null) builder.cancellationPolicy((String) data.get("cancellationPolicy"));
        if (data.get("fulfillmentPolicy") != null) builder.fulfillmentPolicy((String) data.get("fulfillmentPolicy"));
        
        if (data.get("documentRequirements") != null) {
            @SuppressWarnings("unchecked")
            List<String> documentRequirements = (List<String>) data.get("documentRequirements");
            builder.documentRequirements(documentRequirements);
        }
        
        if (data.get("consentLetterTemplate") != null) builder.consentLetterTemplate((String) data.get("consentLetterTemplate"));
        
        return builder.build();
    }

    private void updateServiceTemplateFromMap(ServiceTemplate template, Map<String, Object> data) {
        if (data.get("name") != null) template.setName((String) data.get("name"));
        if (data.get("description") != null) template.setDescription((String) data.get("description"));
        if (data.get("templateVersion") != null) template.setTemplateVersion((String) data.get("templateVersion"));
        if (data.get("status") != null) {
            template.setStatus(ServiceTemplate.TemplateStatus.valueOf((String) data.get("status")));
        }
        
        // Handle complex objects
        if (data.get("fieldConfiguration") != null) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> fieldConfigList = (List<Map<String, Object>>) data.get("fieldConfiguration");
            List<ServiceTemplate.FieldConfiguration> fieldConfigs = fieldConfigList.stream()
                    .map(this::convertMapToFieldConfiguration)
                    .collect(Collectors.toList());
            template.setFieldConfiguration(fieldConfigs);
        }
    }

    private ServiceTemplate.FieldConfiguration convertMapToFieldConfiguration(Map<String, Object> data) {
        return ServiceTemplate.FieldConfiguration.builder()
                .fieldId((String) data.get("fieldId"))
                .order((Integer) data.get("order"))
                .groupId((String) data.get("groupId"))
                .required((Boolean) data.get("required"))
                .build();
    }

    private ServiceTemplate cloneServiceTemplate(ServiceTemplate original, String newName) {
        ServiceTemplate clone = ServiceTemplate.builder()
                .name(newName)
                .description(original.getDescription())
                .templateVersion("1.0.0")
                .status(ServiceTemplate.TemplateStatus.DRAFT)
                .fieldConfiguration(new ArrayList<>(original.getFieldConfiguration()))
                .bookingUnits(new ArrayList<>(original.getBookingUnits()))
                .cancellationPolicy(original.getCancellationPolicy())
                .fulfillmentPolicy(original.getFulfillmentPolicy())
                .documentRequirements(new ArrayList<>(original.getDocumentRequirements()))
                .consentLetterTemplate(original.getConsentLetterTemplate())
                .serviceProperties(new ArrayList<>(original.getServiceProperties()))
                .configuration(original.getConfiguration())
                .metadata(original.getMetadata())
                .validationRules(original.getValidationRules())
                .build();
        
        // Reset analytics for clone
        clone.setAnalytics(new ServiceTemplate.TemplateAnalytics());
        
        return clone;
    }

    // Similar conversion methods for other entities (ServiceProperty, DynamicField, etc.)
    
    private Map<String, Object> convertServicePropertyToMap(ServiceProperty property) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", property.getId());
        map.put("name", property.getName());
        map.put("label", property.getLabel());
        map.put("propertyType", property.getPropertyType() != null ? property.getPropertyType().name() : null);
        map.put("category", property.getCategory() != null ? property.getCategory().name() : null);
        map.put("description", property.getDescription());
        map.put("required", property.getRequired());
        map.put("defaultValue", property.getDefaultValue());
        map.put("order", property.getOrder());
        map.put("status", property.getStatus() != null ? property.getStatus().name() : null);
        map.put("createdAt", property.getCreatedAt());
        map.put("updatedAt", property.getUpdatedAt());
        map.put("isDeleted", property.getIsDeleted());
        return map;
    }

    private ServiceProperty convertMapToServiceProperty(Map<String, Object> data) {
        ServiceProperty.ServicePropertyBuilder builder = ServiceProperty.builder();
        
        if (data.get("name") != null) builder.name((String) data.get("name"));
        if (data.get("label") != null) builder.label((String) data.get("label"));
        if (data.get("description") != null) builder.description((String) data.get("description"));
        if (data.get("required") != null) builder.required((Boolean) data.get("required"));
        if (data.get("defaultValue") != null) builder.defaultValue((String) data.get("defaultValue"));
        if (data.get("order") != null) builder.order((Integer) data.get("order"));
        
        return builder.build();
    }

    private void updateServicePropertyFromMap(ServiceProperty property, Map<String, Object> data) {
        if (data.get("name") != null) property.setName((String) data.get("name"));
        if (data.get("label") != null) property.setLabel((String) data.get("label"));
        if (data.get("description") != null) property.setDescription((String) data.get("description"));
        if (data.get("required") != null) property.setRequired((Boolean) data.get("required"));
        if (data.get("defaultValue") != null) property.setDefaultValue((String) data.get("defaultValue"));
        if (data.get("order") != null) property.setOrder((Integer) data.get("order"));
    }

    private ServiceProperty cloneServiceProperty(ServiceProperty original, String newName) {
        return ServiceProperty.builder()
                .name(newName)
                .label(original.getLabel())
                .propertyType(original.getPropertyType())
                .category(original.getCategory())
                .description(original.getDescription())
                .required(original.getRequired())
                .defaultValue(original.getDefaultValue())
                .order(original.getOrder())
                .build();
    }

    private Map<String, Object> convertDynamicFieldToMap(DynamicField field) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", field.getId());
        map.put("name", field.getName());
        map.put("label", field.getLabel());
        map.put("type", field.getType() != null ? field.getType().name() : null);
        map.put("description", field.getDescription());
        map.put("required", field.getRequired() != null ? field.getRequired() : false);
        map.put("order", field.getOrder());
        map.put("groupId", field.getGroupId());
        map.put("createdAt", field.getCreatedAt());
        map.put("updatedAt", field.getUpdatedAt());
        map.put("isDeleted", field.getIsDeleted());
        return map;
    }

    private DynamicField convertMapToDynamicField(Map<String, Object> data) {
        DynamicField.DynamicFieldBuilder builder = DynamicField.builder();
        
        // Handle both "name" and "fieldName" from frontend
        String fieldName = null;
        if (data.get("name") != null) {
            fieldName = (String) data.get("name");
        } else if (data.get("fieldName") != null) {
            fieldName = (String) data.get("fieldName");
        }
        if (fieldName != null) builder.name(fieldName);
        
        // Handle both "label" and "displayName" from frontend
        String fieldLabel = null;
        if (data.get("label") != null) {
            fieldLabel = (String) data.get("label");
        } else if (data.get("displayName") != null) {
            fieldLabel = (String) data.get("displayName");
        }
        if (fieldLabel != null) builder.label(fieldLabel);
        
        if (data.get("description") != null) builder.description((String) data.get("description"));
        if (data.get("required") != null) builder.required((Boolean) data.get("required"));
        if (data.get("order") != null) builder.order((Integer) data.get("order"));
        if (data.get("groupId") != null) builder.groupId((String) data.get("groupId"));
        
        // Handle both "type" and "fieldType" fields from frontend, convert to uppercase
        String fieldTypeStr = null;
        if (data.get("fieldType") != null) {
            fieldTypeStr = (String) data.get("fieldType");
        } else if (data.get("type") != null) {
            fieldTypeStr = (String) data.get("type");
        }
        
        if (fieldTypeStr != null) {
            try {
                builder.type(DynamicField.FieldType.valueOf(fieldTypeStr.toUpperCase()));
            } catch (IllegalArgumentException e) {
                log.error("Invalid field type: {}. Available types: TEXT, EMAIL, PHONE, NUMBER, DROPDOWN, RADIO, CHECKBOX, DATE, TIME, FILE, TEXTAREA, ADDRESS, SIGNATURE", fieldTypeStr);
                throw new BusinessException("INVALID_FIELD_TYPE", 
                    "Invalid field type '" + fieldTypeStr + "'. Must be one of: TEXT, EMAIL, PHONE, NUMBER, DROPDOWN, RADIO, CHECKBOX, DATE, TIME, FILE, TEXTAREA, ADDRESS, SIGNATURE");
            }
        }
        
        return builder.build();
    }

    private void updateDynamicFieldFromMap(DynamicField field, Map<String, Object> data) {
        // Handle both "name" and "fieldName" from frontend
        if (data.get("name") != null) {
            field.setName((String) data.get("name"));
        } else if (data.get("fieldName") != null) {
            field.setName((String) data.get("fieldName"));
        }
        
        // Handle both "label" and "displayName" from frontend
        if (data.get("label") != null) {
            field.setLabel((String) data.get("label"));
        } else if (data.get("displayName") != null) {
            field.setLabel((String) data.get("displayName"));
        }
        
        if (data.get("description") != null) field.setDescription((String) data.get("description"));
        if (data.get("required") != null) field.setRequired((Boolean) data.get("required"));
        if (data.get("order") != null) field.setOrder((Integer) data.get("order"));
        if (data.get("groupId") != null) field.setGroupId((String) data.get("groupId"));
        
        // Handle both "type" and "fieldType" fields from frontend, convert to uppercase
        String fieldTypeStr = null;
        if (data.get("fieldType") != null) {
            fieldTypeStr = (String) data.get("fieldType");
        } else if (data.get("type") != null) {
            fieldTypeStr = (String) data.get("type");
        }
        
        if (fieldTypeStr != null) {
            try {
                field.setType(DynamicField.FieldType.valueOf(fieldTypeStr.toUpperCase()));
            } catch (IllegalArgumentException e) {
                log.error("Invalid field type: {}. Available types: TEXT, EMAIL, PHONE, NUMBER, DROPDOWN, RADIO, CHECKBOX, DATE, TIME, FILE, TEXTAREA, ADDRESS, SIGNATURE", fieldTypeStr);
                throw new BusinessException("INVALID_FIELD_TYPE", 
                    "Invalid field type '" + fieldTypeStr + "'. Must be one of: TEXT, EMAIL, PHONE, NUMBER, DROPDOWN, RADIO, CHECKBOX, DATE, TIME, FILE, TEXTAREA, ADDRESS, SIGNATURE");
            }
        }
    }

    private Map<String, Object> convertBookingUnitToMap(BookingUnit unit) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", unit.getId());
        map.put("name", unit.getName());
        map.put("description", unit.getDescription());
        map.put("unitType", unit.getUnitType());
        map.put("status", unit.getStatus() != null ? unit.getStatus().name() : null);
        map.put("createdAt", unit.getCreatedAt());
        map.put("updatedAt", unit.getUpdatedAt());
        map.put("isDeleted", unit.getIsDeleted());
        return map;
    }

    private BookingUnit convertMapToBookingUnit(Map<String, Object> data) {
        BookingUnit.BookingUnitBuilder builder = BookingUnit.builder();
        
        if (data.get("name") != null) builder.name((String) data.get("name"));
        if (data.get("description") != null) builder.description((String) data.get("description"));
        if (data.get("unitType") != null) builder.unitType((String) data.get("unitType"));
        
        return builder.build();
    }

    private void updateBookingUnitFromMap(BookingUnit unit, Map<String, Object> data) {
        if (data.get("name") != null) unit.setName((String) data.get("name"));
        if (data.get("description") != null) unit.setDescription((String) data.get("description"));
        if (data.get("unitType") != null) unit.setUnitType((String) data.get("unitType"));
    }

    // Policy conversion methods removed - now handled by PolicyService

    private Map<String, Object> convertDocumentRequiredToMap(DocumentRequired document) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", document.getId());
        map.put("name", document.getName());
        map.put("description", document.getDescription());
        map.put("documentType", document.getDocumentType() != null ? document.getDocumentType().name() : null);
        map.put("category", document.getCategory() != null ? document.getCategory().name() : null);
        map.put("required", document.getRequired() != null ? document.getRequired() : false);
        
        // Add file validation fields
        if (document.getFileValidation() != null) {
            map.put("fileValidation", document.getFileValidation());
        }
        
        // Add verification settings
        if (document.getVerification() != null) {
            map.put("verification", document.getVerification());
        }
        
        // Add usage rules
        if (document.getUsageRules() != null) {
            map.put("usageRules", document.getUsageRules());
        }
        
        // Add compliance settings
        if (document.getCompliance() != null) {
            map.put("compliance", document.getCompliance());
        }
        
        // Add display settings
        if (document.getDisplay() != null) {
            map.put("display", document.getDisplay());
        }
        
        // Add helper methods results safely
        try {
            map.put("displayName", document.getDisplayName());
        } catch (Exception e) {
            map.put("displayName", document.getName());
            log.warn("Error getting display name for document {}: {}", document.getId(), e.getMessage());
        }
        
        try {
            map.put("uploadInstructions", document.getUploadInstructions());
        } catch (Exception e) {
            map.put("uploadInstructions", "Upload your " + document.getName());
            log.warn("Error getting upload instructions for document {}: {}", document.getId(), e.getMessage());
        }
        
        map.put("createdAt", document.getCreatedAt());
        map.put("updatedAt", document.getUpdatedAt());
        map.put("isDeleted", document.getIsDeleted());
        return map;
    }

    private DocumentRequired convertMapToDocumentRequired(Map<String, Object> data) {
        DocumentRequired.DocumentRequiredBuilder builder = DocumentRequired.builder();
        
        // Basic fields
        if (data.get("name") != null) builder.name((String) data.get("name"));
        if (data.get("description") != null) builder.description((String) data.get("description"));
        if (data.get("required") != null) builder.required((Boolean) data.get("required"));
        
        // Handle document type
        if (data.get("documentType") != null) {
            try {
                String docTypeStr = (String) data.get("documentType");
                builder.documentType(DocumentRequired.DocumentType.valueOf(docTypeStr.toUpperCase()));
            } catch (IllegalArgumentException e) {
                log.error("Invalid document type: {}", data.get("documentType"));
                builder.documentType(DocumentRequired.DocumentType.OTHER);
            }
        }
        
        // Handle category
        if (data.get("category") != null) {
            try {
                String categoryStr = (String) data.get("category");
                builder.category(DocumentRequired.DocumentCategory.valueOf(categoryStr.toUpperCase()));
            } catch (IllegalArgumentException e) {
                log.error("Invalid category: {}", data.get("category"));
                builder.category(DocumentRequired.DocumentCategory.CUSTOMER);
            }
        }
        
        return builder.build();
    }

    private void updateDocumentRequiredFromMap(DocumentRequired document, Map<String, Object> data) {
        // Basic fields
        if (data.get("name") != null) document.setName((String) data.get("name"));
        if (data.get("description") != null) document.setDescription((String) data.get("description"));
        if (data.get("required") != null) document.setRequired((Boolean) data.get("required"));
        
        // Handle document type
        if (data.get("documentType") != null) {
            try {
                String docTypeStr = (String) data.get("documentType");
                document.setDocumentType(DocumentRequired.DocumentType.valueOf(docTypeStr.toUpperCase()));
            } catch (IllegalArgumentException e) {
                log.error("Invalid document type: {}", data.get("documentType"));
                document.setDocumentType(DocumentRequired.DocumentType.OTHER);
            }
        }
        
        // Handle category
        if (data.get("category") != null) {
            try {
                String categoryStr = (String) data.get("category");
                document.setCategory(DocumentRequired.DocumentCategory.valueOf(categoryStr.toUpperCase()));
            } catch (IllegalArgumentException e) {
                log.error("Invalid category: {}", data.get("category"));
                document.setCategory(DocumentRequired.DocumentCategory.CUSTOMER);
            }
        }
        
        // Note: Complex objects like fileValidation, verification, etc. would need
        // more sophisticated handling if frontend sends them. For now, keeping simple.
    }

    private Map<String, Object> convertConsentLetterTemplateToMap(ConsentLetterTemplate template) {
        Map<String, Object> map = new HashMap<>();
        
        // Basic fields
        map.put("id", template.getId());
        map.put("name", template.getName());
        map.put("description", template.getDescription());
        map.put("templateType", template.getTemplateType() != null ? template.getTemplateType().name() : null);
        map.put("language", template.getLanguage());
        map.put("templateVersion", template.getTemplateVersion());
        map.put("status", template.getStatus() != null ? template.getStatus().name() : null);
        map.put("createdAt", template.getCreatedAt());
        map.put("updatedAt", template.getUpdatedAt());
        map.put("isDeleted", template.getIsDeleted());
        
        // Complex nested JSON objects - serialize using ObjectMapper
        try {
            // Template Content
            if (template.getContent() != null) {
                map.put("content", objectMapper.convertValue(template.getContent(), Map.class));
            }
            
            // Legal Compliance
            if (template.getLegalCompliance() != null) {
                map.put("legalCompliance", objectMapper.convertValue(template.getLegalCompliance(), Map.class));
            }
            
            // Variable Configuration
            if (template.getVariableConfiguration() != null) {
                map.put("variableConfiguration", objectMapper.convertValue(template.getVariableConfiguration(), Map.class));
            }
            
            // OTP Approval Config
            if (template.getOtpApprovalConfig() != null) {
                map.put("otpApprovalConfig", objectMapper.convertValue(template.getOtpApprovalConfig(), Map.class));
            }
            
            // Translations Map<String, TemplateContent>
            if (template.getTranslations() != null && !template.getTranslations().isEmpty()) {
                map.put("translations", objectMapper.convertValue(template.getTranslations(), Map.class));
            }
            
            // Usage Analytics
            if (template.getUsageAnalytics() != null) {
                map.put("usageAnalytics", objectMapper.convertValue(template.getUsageAnalytics(), Map.class));
            }
            
            // Template Metadata
            if (template.getMetadata() != null) {
                map.put("metadata", objectMapper.convertValue(template.getMetadata(), Map.class));
            }
            
        } catch (Exception e) {
            log.error("Error converting ConsentLetterTemplate complex fields to map for template ID {}: {}", 
                template.getId(), e.getMessage());
            // Continue with basic fields - don't fail completely
        }
        
        // Helper method results
        try {
            map.put("isReadyForActivation", template.isReadyForActivation());
            map.put("requiresLegalReview", template.requiresLegalReview());
            map.put("allAvailableVariables", template.getAllAvailableVariables());
        } catch (Exception e) {
            log.warn("Error getting helper method results for template {}: {}", template.getId(), e.getMessage());
        }
        
        return map;
    }

    private ConsentLetterTemplate convertMapToConsentLetterTemplate(Map<String, Object> data) {
        ConsentLetterTemplate.ConsentLetterTemplateBuilder builder = ConsentLetterTemplate.builder();
        
        // Basic fields
        if (data.get("name") != null) builder.name((String) data.get("name"));
        if (data.get("description") != null) builder.description((String) data.get("description"));
        if (data.get("language") != null) builder.language((String) data.get("language"));
        if (data.get("templateVersion") != null) builder.templateVersion((String) data.get("templateVersion"));
        
        // Handle TemplateType enum
        if (data.get("templateType") != null) {
            try {
                String templateTypeStr = (String) data.get("templateType");
                builder.templateType(ConsentLetterTemplate.TemplateType.valueOf(templateTypeStr.toUpperCase()));
            } catch (IllegalArgumentException e) {
                log.warn("Invalid templateType: {}. Using CUSTOM as default", data.get("templateType"));
                builder.templateType(ConsentLetterTemplate.TemplateType.CUSTOM);
            }
        }
        
        // Handle TemplateStatus enum
        if (data.get("status") != null) {
            try {
                String statusStr = (String) data.get("status");
                builder.status(ConsentLetterTemplate.TemplateStatus.valueOf(statusStr.toUpperCase()));
            } catch (IllegalArgumentException e) {
                log.warn("Invalid status: {}. Using DRAFT as default", data.get("status"));
                builder.status(ConsentLetterTemplate.TemplateStatus.DRAFT);
            }
        }
        
        // Handle complex nested objects using ObjectMapper
        try {
            // Template Content
            if (data.get("content") != null) {
                ConsentLetterTemplate.TemplateContent content = objectMapper.convertValue(
                    data.get("content"), ConsentLetterTemplate.TemplateContent.class);
                builder.content(content);
            }
            
            // Legal Compliance
            if (data.get("legalCompliance") != null) {
                ConsentLetterTemplate.LegalCompliance legalCompliance = objectMapper.convertValue(
                    data.get("legalCompliance"), ConsentLetterTemplate.LegalCompliance.class);
                builder.legalCompliance(legalCompliance);
            }
            
            // Variable Configuration
            if (data.get("variableConfiguration") != null) {
                ConsentLetterTemplate.VariableConfiguration variableConfiguration = objectMapper.convertValue(
                    data.get("variableConfiguration"), ConsentLetterTemplate.VariableConfiguration.class);
                builder.variableConfiguration(variableConfiguration);
            }
            
            // OTP Approval Config
            if (data.get("otpApprovalConfig") != null) {
                ConsentLetterTemplate.OtpApprovalConfig otpApprovalConfig = objectMapper.convertValue(
                    data.get("otpApprovalConfig"), ConsentLetterTemplate.OtpApprovalConfig.class);
                builder.otpApprovalConfig(otpApprovalConfig);
            }
            
            // Translations Map<String, TemplateContent>
            if (data.get("translations") != null) {
                TypeReference<Map<String, ConsentLetterTemplate.TemplateContent>> typeRef = 
                    new TypeReference<Map<String, ConsentLetterTemplate.TemplateContent>>() {};
                Map<String, ConsentLetterTemplate.TemplateContent> translations = 
                    objectMapper.convertValue(data.get("translations"), typeRef);
                builder.translations(translations);
            }
            
            // Usage Analytics
            if (data.get("usageAnalytics") != null) {
                ConsentLetterTemplate.UsageAnalytics usageAnalytics = objectMapper.convertValue(
                    data.get("usageAnalytics"), ConsentLetterTemplate.UsageAnalytics.class);
                builder.usageAnalytics(usageAnalytics);
            }
            
            // Template Metadata
            if (data.get("metadata") != null) {
                ConsentLetterTemplate.TemplateMetadata metadata = objectMapper.convertValue(
                    data.get("metadata"), ConsentLetterTemplate.TemplateMetadata.class);
                builder.metadata(metadata);
            }
            
        } catch (Exception e) {
            log.error("Error converting complex fields from map to ConsentLetterTemplate: {}", e.getMessage());
            // Continue with default values - don't fail completely
        }
        
        return builder.build();
    }

    private void updateConsentLetterTemplateFromMap(ConsentLetterTemplate template, Map<String, Object> data) {
        // Basic fields
        if (data.get("name") != null) template.setName((String) data.get("name"));
        if (data.get("description") != null) template.setDescription((String) data.get("description"));
        if (data.get("language") != null) template.setLanguage((String) data.get("language"));
        if (data.get("templateVersion") != null) template.setTemplateVersion((String) data.get("templateVersion"));
        
        // Handle TemplateType enum
        if (data.get("templateType") != null) {
            try {
                String templateTypeStr = (String) data.get("templateType");
                template.setTemplateType(ConsentLetterTemplate.TemplateType.valueOf(templateTypeStr.toUpperCase()));
            } catch (IllegalArgumentException e) {
                log.warn("Invalid templateType during update: {}. Keeping existing value", data.get("templateType"));
            }
        }
        
        // Handle TemplateStatus enum
        if (data.get("status") != null) {
            try {
                String statusStr = (String) data.get("status");
                template.setStatus(ConsentLetterTemplate.TemplateStatus.valueOf(statusStr.toUpperCase()));
            } catch (IllegalArgumentException e) {
                log.warn("Invalid status during update: {}. Keeping existing value", data.get("status"));
            }
        }
        
        // Handle complex nested objects using ObjectMapper
        try {
            // Template Content
            if (data.get("content") != null) {
                ConsentLetterTemplate.TemplateContent content = objectMapper.convertValue(
                    data.get("content"), ConsentLetterTemplate.TemplateContent.class);
                template.setContent(content);
            }
            
            // Legal Compliance
            if (data.get("legalCompliance") != null) {
                ConsentLetterTemplate.LegalCompliance legalCompliance = objectMapper.convertValue(
                    data.get("legalCompliance"), ConsentLetterTemplate.LegalCompliance.class);
                template.setLegalCompliance(legalCompliance);
            }
            
            // Variable Configuration
            if (data.get("variableConfiguration") != null) {
                ConsentLetterTemplate.VariableConfiguration variableConfiguration = objectMapper.convertValue(
                    data.get("variableConfiguration"), ConsentLetterTemplate.VariableConfiguration.class);
                template.setVariableConfiguration(variableConfiguration);
            }
            
            // OTP Approval Config
            if (data.get("otpApprovalConfig") != null) {
                ConsentLetterTemplate.OtpApprovalConfig otpApprovalConfig = objectMapper.convertValue(
                    data.get("otpApprovalConfig"), ConsentLetterTemplate.OtpApprovalConfig.class);
                template.setOtpApprovalConfig(otpApprovalConfig);
            }
            
            // Translations Map<String, TemplateContent>
            if (data.get("translations") != null) {
                TypeReference<Map<String, ConsentLetterTemplate.TemplateContent>> typeRef = 
                    new TypeReference<Map<String, ConsentLetterTemplate.TemplateContent>>() {};
                Map<String, ConsentLetterTemplate.TemplateContent> translations = 
                    objectMapper.convertValue(data.get("translations"), typeRef);
                template.setTranslations(translations);
            }
            
            // Usage Analytics
            if (data.get("usageAnalytics") != null) {
                ConsentLetterTemplate.UsageAnalytics usageAnalytics = objectMapper.convertValue(
                    data.get("usageAnalytics"), ConsentLetterTemplate.UsageAnalytics.class);
                template.setUsageAnalytics(usageAnalytics);
            }
            
            // Template Metadata
            if (data.get("metadata") != null) {
                ConsentLetterTemplate.TemplateMetadata metadata = objectMapper.convertValue(
                    data.get("metadata"), ConsentLetterTemplate.TemplateMetadata.class);
                template.setMetadata(metadata);
            }
            
        } catch (Exception e) {
            log.error("Error updating ConsentLetterTemplate complex fields from map: {}", e.getMessage());
            // Continue without failing completely - keeps existing values
        }
    }
}
