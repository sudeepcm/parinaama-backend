package com.parinaama.platform.service;

import com.parinaama.entities.template.BusinessCategory;
import com.parinaama.platform.dto.BusinessCategoryDto;
import com.parinaama.platform.mapper.BusinessCategoryMapper;
import com.parinaama.platform.repository.BusinessCategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for BusinessCategory operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class BusinessCategoryService {

    private final BusinessCategoryRepository businessCategoryRepository;
    private final BusinessCategoryMapper businessCategoryMapper;

    /**
     * Get all active business categories
     */
    public List<BusinessCategoryDto> getAllActiveCategories() {
        log.debug("Getting all active business categories");
        List<BusinessCategory> categories = businessCategoryRepository.findAllActive();
        return businessCategoryMapper.toDtoList(categories);
    }

    /**
     * Get all active business categories with localized content
     */
    public List<BusinessCategoryDto> getAllActiveCategories(String languageCode) {
        log.debug("Getting all active business categories for language: {}", languageCode);
        List<BusinessCategory> categories = businessCategoryRepository.findAllActive();
        return businessCategoryMapper.toDtoList(categories, languageCode);
    }

    /**
     * Get all business categories with pagination
     */
    public Page<BusinessCategoryDto> getAllCategories(Pageable pageable) {
        log.debug("Getting all business categories with pagination: {}", pageable);
        Page<BusinessCategory> categories = businessCategoryRepository.findAllNotDeleted(pageable);
        return categories.map(businessCategoryMapper::toDto);
    }

    /**
     * Get business category by ID
     */
    public Optional<BusinessCategoryDto> getCategoryById(UUID id) {
        log.debug("Getting business category by id: {}", id);
        Optional<BusinessCategory> category = businessCategoryRepository.findById(id);
        return category.map(businessCategoryMapper::toDto);
    }

    /**
     * Get business category by ID with localized content
     */
    public Optional<BusinessCategoryDto> getCategoryById(UUID id, String languageCode) {
        log.debug("Getting business category by id: {} for language: {}", id, languageCode);
        Optional<BusinessCategory> category = businessCategoryRepository.findById(id);
        return category.map(cat -> businessCategoryMapper.toDto(cat, languageCode));
    }

    /**
     * Get business category by code
     */
    public Optional<BusinessCategoryDto> getCategoryByCode(String code) {
        log.debug("Getting business category by code: {}", code);
        Optional<BusinessCategory> category = businessCategoryRepository.findByCode(code);
        return category.map(businessCategoryMapper::toDto);
    }

    /**
     * Get active business category by code
     */
    public Optional<BusinessCategoryDto> getActiveCategoryByCode(String code) {
        log.debug("Getting active business category by code: {}", code);
        Optional<BusinessCategory> category = businessCategoryRepository.findActiveByCode(code);
        return category.map(businessCategoryMapper::toDto);
    }

    /**
     * Search business categories by name
     */
    public List<BusinessCategoryDto> searchCategories(String search) {
        log.debug("Searching business categories with term: {}", search);
        List<BusinessCategory> categories = businessCategoryRepository.searchByName(search);
        return businessCategoryMapper.toDtoList(categories);
    }

    /**
     * Search business categories by name with localized content
     */
    public List<BusinessCategoryDto> searchCategories(String search, String languageCode) {
        log.debug("Searching business categories with term: {} for language: {}", search, languageCode);
        List<BusinessCategory> categories = businessCategoryRepository.searchByName(search);
        return businessCategoryMapper.toDtoList(categories, languageCode);
    }

    /**
     * Create a new business category
     */
    @Transactional
    public BusinessCategoryDto createCategory(BusinessCategoryDto categoryDto) {
        log.debug("Creating new business category: {}", categoryDto.getName());
        
        // Validate unique code
        if (businessCategoryRepository.existsByCodeExcludingId(categoryDto.getCode(), null)) {
            throw new IllegalArgumentException("Business category with code '" + categoryDto.getCode() + "' already exists");
        }

        BusinessCategory category = BusinessCategory.builder()
                .name(categoryDto.getName())
                .code(categoryDto.getCode())
                .description(categoryDto.getDescription())
                .icon(categoryDto.getIcon())
                .color(categoryDto.getColor())
                .isActive(categoryDto.getIsActive() != null ? categoryDto.getIsActive() : true)
                .displayOrder(categoryDto.getDisplayOrder() != null ? categoryDto.getDisplayOrder() : 0)
                .nameTranslations(categoryDto.getNameTranslations() != null ? categoryDto.getNameTranslations() : new java.util.HashMap<>())
                .descriptionTranslations(categoryDto.getDescriptionTranslations() != null ? categoryDto.getDescriptionTranslations() : new java.util.HashMap<>())
                .build();

        BusinessCategory savedCategory = businessCategoryRepository.save(category);
        log.info("Created business category: {} with id: {}", savedCategory.getName(), savedCategory.getId());
        
        return businessCategoryMapper.toDto(savedCategory);
    }

    /**
     * Update an existing business category
     */
    @Transactional
    public Optional<BusinessCategoryDto> updateCategory(UUID id, BusinessCategoryDto categoryDto) {
        log.debug("Updating business category with id: {}", id);
        
        Optional<BusinessCategory> categoryOpt = businessCategoryRepository.findById(id);
        if (categoryOpt.isEmpty()) {
            log.warn("Business category not found with id: {}", id);
            return Optional.empty();
        }

        BusinessCategory category = categoryOpt.get();
        
        // Validate unique code if changed
        if (!category.getCode().equals(categoryDto.getCode()) && 
            businessCategoryRepository.existsByCodeExcludingId(categoryDto.getCode(), id)) {
            throw new IllegalArgumentException("Business category with code '" + categoryDto.getCode() + "' already exists");
        }

        businessCategoryMapper.updateEntityFromDto(category, categoryDto);
        BusinessCategory savedCategory = businessCategoryRepository.save(category);
        
        log.info("Updated business category: {} with id: {}", savedCategory.getName(), savedCategory.getId());
        return Optional.of(businessCategoryMapper.toDto(savedCategory));
    }

    /**
     * Soft delete a business category
     */
    @Transactional
    public boolean deleteCategory(UUID id) {
        log.debug("Soft deleting business category with id: {}", id);
        
        Optional<BusinessCategory> categoryOpt = businessCategoryRepository.findById(id);
        if (categoryOpt.isEmpty()) {
            log.warn("Business category not found with id: {}", id);
            return false;
        }

        BusinessCategory category = categoryOpt.get();
        category.setIsDeleted(true);
        category.setIsActive(false);
        businessCategoryRepository.save(category);
        
        log.info("Soft deleted business category: {} with id: {}", category.getName(), category.getId());
        return true;
    }

    /**
     * Activate/deactivate a business category
     */
    @Transactional
    public Optional<BusinessCategoryDto> toggleCategoryStatus(UUID id, boolean isActive) {
        log.debug("Toggling business category status to {} for id: {}", isActive, id);
        
        Optional<BusinessCategory> categoryOpt = businessCategoryRepository.findById(id);
        if (categoryOpt.isEmpty()) {
            log.warn("Business category not found with id: {}", id);
            return Optional.empty();
        }

        BusinessCategory category = categoryOpt.get();
        category.setIsActive(isActive);
        BusinessCategory savedCategory = businessCategoryRepository.save(category);
        
        log.info("Updated business category status to {} for: {}", isActive, savedCategory.getName());
        return Optional.of(businessCategoryMapper.toDto(savedCategory));
    }

    /**
     * Get count of active categories
     */
    public long getActiveCategoriesCount() {
        long count = businessCategoryRepository.countActive();
        log.debug("Active business categories count: {}", count);
        return count;
    }
}