package com.parinaama.platform.mapper;

import com.parinaama.entities.template.BusinessCategory;
import com.parinaama.platform.dto.BusinessCategoryDto;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper for BusinessCategory entity and DTO conversions
 */
@Component
public class BusinessCategoryMapper {

    /**
     * Convert entity to DTO
     */
    public BusinessCategoryDto toDto(BusinessCategory entity) {
        if (entity == null) {
            return null;
        }

        return BusinessCategoryDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .code(entity.getCode())
                .description(entity.getDescription())
                .icon(entity.getIcon())
                .color(entity.getColor())
                .isActive(entity.getIsActive())
                .displayOrder(entity.getDisplayOrder())
                .nameTranslations(entity.getNameTranslations())
                .descriptionTranslations(entity.getDescriptionTranslations())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .createdBy(entity.getCreatedBy())
                .updatedBy(entity.getUpdatedBy())
                .build();
    }

    /**
     * Convert entity to DTO with localized content
     */
    public BusinessCategoryDto toDto(BusinessCategory entity, String languageCode) {
        if (entity == null) {
            return null;
        }

        BusinessCategoryDto dto = toDto(entity);
        if (languageCode != null) {
            dto.setLocalizedName(entity.getLocalizedName(languageCode));
            dto.setLocalizedDescription(entity.getLocalizedDescription(languageCode));
        }
        return dto;
    }

    /**
     * Convert entity list to DTO list
     */
    public List<BusinessCategoryDto> toDtoList(List<BusinessCategory> entities) {
        if (entities == null) {
            return null;
        }

        return entities.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Convert entity list to DTO list with localized content
     */
    public List<BusinessCategoryDto> toDtoList(List<BusinessCategory> entities, String languageCode) {
        if (entities == null) {
            return null;
        }

        return entities.stream()
                .map(entity -> toDto(entity, languageCode))
                .collect(Collectors.toList());
    }

    /**
     * Update entity from DTO (for updates)
     */
    public void updateEntityFromDto(BusinessCategory entity, BusinessCategoryDto dto) {
        if (entity == null || dto == null) {
            return;
        }

        if (dto.getName() != null) {
            entity.setName(dto.getName());
        }
        if (dto.getCode() != null) {
            entity.setCode(dto.getCode());
        }
        if (dto.getDescription() != null) {
            entity.setDescription(dto.getDescription());
        }
        if (dto.getIcon() != null) {
            entity.setIcon(dto.getIcon());
        }
        if (dto.getColor() != null) {
            entity.setColor(dto.getColor());
        }
        if (dto.getIsActive() != null) {
            entity.setIsActive(dto.getIsActive());
        }
        if (dto.getDisplayOrder() != null) {
            entity.setDisplayOrder(dto.getDisplayOrder());
        }
        if (dto.getNameTranslations() != null) {
            entity.setNameTranslations(dto.getNameTranslations());
        }
        if (dto.getDescriptionTranslations() != null) {
            entity.setDescriptionTranslations(dto.getDescriptionTranslations());
        }
    }
}