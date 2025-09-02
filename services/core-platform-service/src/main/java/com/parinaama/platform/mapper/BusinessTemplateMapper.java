package com.parinaama.platform.mapper;

import com.parinaama.entities.template.BusinessTemplate;
import com.parinaama.entities.template.CustomField;
import com.parinaama.entities.template.FieldOption;
import com.parinaama.platform.dto.*;
import org.mapstruct.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * MapStruct mapper for BusinessTemplate entities and DTOs
 */
@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface BusinessTemplateMapper {

    /**
     * Convert entity to DTO with language support
     */
    @Mapping(target = "totalCustomFields", expression = "java(entity.getCustomFields().size())")
    @Mapping(target = "requiredFieldsCount", expression = "java(countRequiredFields(entity.getCustomFields()))")
    @Mapping(target = "hasFileUploadFields", expression = "java(hasFileUploadFields(entity.getCustomFields()))")
    BusinessTemplateDto toDto(BusinessTemplate entity, @Context String language);

    /**
     * Convert DTO to entity for creation
     */
    @Mapping(target = "customFields", source = "customFields", qualifiedByName = "mapCustomFields")
    BusinessTemplate toEntity(BusinessTemplateRequest request);

    /**
     * Update existing entity from request
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "isDeleted", ignore = true)
    @Mapping(target = "customFields", source = "customFields", qualifiedByName = "mapCustomFields")
    void updateEntity(@MappingTarget BusinessTemplate entity, BusinessTemplateRequest request);

    /**
     * Clone entity with new name
     */
    @Mapping(target = "name", source = "newName")
    @Mapping(target = "isActive", constant = "false")
    @Mapping(target = "isDeleted", constant = "false")
    BusinessTemplate cloneEntity(BusinessTemplate original, String newName);

    /**
     * Map custom field entity to DTO
     */
    @Mapping(target = "hasOptions", expression = "java(entity.hasOptions())")
    @Mapping(target = "isFileUploadField", expression = "java(entity.isFileUploadField())")
    CustomFieldDto toCustomFieldDto(CustomField entity);

    /**
     * Map custom field request to entity
     */
    @Mapping(target = "businessTemplate", ignore = true)
    @Mapping(target = "options", source = "options", qualifiedByName = "mapFieldOptions")
    CustomField toCustomFieldEntity(CustomFieldRequest request);

    /**
     * Map field option request to entity
     */
    FieldOption toFieldOptionEntity(FieldOptionRequest request);

    /**
     * Map field option entity to DTO
     */
    FieldOptionDto toFieldOptionDto(FieldOption entity);

    /**
     * Custom mapping for custom fields with business template reference
     */
    @Named("mapCustomFields")
    default List<CustomField> mapCustomFields(List<CustomFieldRequest> requests) {
        if (requests == null) return null;
        
        return requests.stream()
                .map(this::toCustomFieldEntity)
                .toList();
    }

    /**
     * Custom mapping for field options
     */
    @Named("mapFieldOptions")
    default List<FieldOption> mapFieldOptions(List<FieldOptionRequest> requests) {
        if (requests == null) return null;
        
        return requests.stream()
                .map(this::toFieldOptionEntity)
                .toList();
    }

    /**
     * Count required fields
     */
    default int countRequiredFields(List<CustomField> customFields) {
        if (customFields == null) return 0;
        return (int) customFields.stream()
                .filter(field -> Boolean.TRUE.equals(field.getIsRequired()))
                .count();
    }

    /**
     * Check if template has file upload fields
     */
    default boolean hasFileUploadFields(List<CustomField> customFields) {
        if (customFields == null) return false;
        return customFields.stream()
                .anyMatch(CustomField::isFileUploadField);
    }

    /**
     * Apply localization based on language context
     */
    @AfterMapping
    default void applyLocalization(@MappingTarget BusinessTemplateDto dto, 
                                   BusinessTemplate entity, 
                                   @Context String language) {
        if (language == null || "en".equals(language)) return;
        
        // Apply template name translation
        if (entity.getNameTranslations() != null && 
            entity.getNameTranslations().containsKey(language)) {
            dto.setName(entity.getNameTranslations().get(language));
        }
        
        // Apply description translation
        if (entity.getDescriptionTranslations() != null && 
            entity.getDescriptionTranslations().containsKey(language)) {
            dto.setDescription(entity.getDescriptionTranslations().get(language));
        }
        
        // Apply custom field translations
        if (dto.getCustomFields() != null) {
            dto.getCustomFields().forEach(fieldDto -> {
                CustomField field = entity.getCustomFields().stream()
                        .filter(f -> f.getId().equals(fieldDto.getId()))
                        .findFirst()
                        .orElse(null);
                
                if (field != null) {
                    String localizedName = field.getLocalizedName(language);
                    if (localizedName != null) {
                        fieldDto.setFieldName(localizedName);
                    }
                    
                    String localizedHelpText = field.getLocalizedHelpText(language);
                    if (localizedHelpText != null) {
                        fieldDto.setHelpText(localizedHelpText);
                    }
                }
            });
        }
    }

    /**
     * Set business template reference for custom fields and initialize defaults
     */
    @AfterMapping
    default void setBusinessTemplateReference(@MappingTarget BusinessTemplate entity,
                                              BusinessTemplateRequest request) {
        // Set defaults for new entities
        if (entity.getId() == null) {
            entity.setIsDeleted(false);
        }
        
        if (entity.getCustomFields() != null) {
            entity.getCustomFields().forEach(field -> field.setBusinessTemplate(entity));
        }
    }

    /**
     * Reset IDs for cloned entity
     */
    @AfterMapping
    default void resetIdsForClone(@MappingTarget BusinessTemplate cloned,
                                  BusinessTemplate original, String newName) {
        // Reset ID to null for new entity
        cloned.setId(null);
        cloned.setCreatedAt(null);
        cloned.setUpdatedAt(null);
        cloned.setVersion(null);
        
        // Reset custom field IDs
        if (cloned.getCustomFields() != null) {
            cloned.getCustomFields().forEach(field -> {
                field.setId(null);
                field.setCreatedAt(null);
                field.setUpdatedAt(null);
                field.setVersion(null);
                field.setBusinessTemplate(cloned);
            });
        }
    }
}