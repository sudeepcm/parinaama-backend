package com.parinaama.platform.repository;

import com.parinaama.entities.template.BusinessTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Business Template Repository
 */
@Repository
public interface BusinessTemplateRepository extends JpaRepository<BusinessTemplate, UUID> {

    /**
     * Find template by ID excluding deleted
     */
    Optional<BusinessTemplate> findByIdAndIsDeletedFalse(UUID id);

    /**
     * Check if template exists by name excluding deleted
     */
    boolean existsByNameAndIsDeletedFalse(String name);


    /**
     * Find all distinct categories
     */
    @Query("SELECT DISTINCT bt.category FROM BusinessTemplate bt WHERE bt.isDeleted = false ORDER BY bt.category")
    List<String> findDistinctCategories();

    /**
     * Find templates by category
     */
    List<BusinessTemplate> findByCategoryAndIsDeletedFalseAndIsActiveTrueOrderByDisplayOrderAsc(String category);

    /**
     * Find all active templates
     */
    List<BusinessTemplate> findByIsDeletedFalseAndIsActiveTrueOrderByDisplayOrderAsc();

    /**
     * Count active templates by category
     */
    @Query("SELECT COUNT(bt) FROM BusinessTemplate bt WHERE bt.category = :category AND bt.isDeleted = false AND bt.isActive = true")
    long countActiveByCategory(@Param("category") String category);

    /**
     * Find templates created by user
     */
    @Query("SELECT bt FROM BusinessTemplate bt WHERE bt.createdBy = :userId AND bt.isDeleted = false ORDER BY bt.createdAt DESC")
    List<BusinessTemplate> findByCreatedByAndIsDeletedFalse(@Param("userId") String userId);

    /**
     * Advanced search with filters
     */
    @Query("SELECT bt FROM BusinessTemplate bt " +
           "WHERE (:category IS NULL OR bt.category = :category) " +
           "AND (:isActive IS NULL OR bt.isActive = :isActive) " +
           "AND (:searchTerm IS NULL OR " +
           "     bt.name LIKE CONCAT('%', :searchTerm, '%') " +
           "     OR bt.description LIKE CONCAT('%', :searchTerm, '%')) " +
           "AND bt.isDeleted = false " +
           "ORDER BY bt.displayOrder ASC, bt.name ASC")
    Page<BusinessTemplate> findWithFilters(@Param("category") String category,
                                         @Param("isActive") Boolean isActive,
                                         @Param("searchTerm") String searchTerm,
                                         Pageable pageable);

    /**
     * Find templates by supported service type
     */
    @Query("SELECT bt FROM BusinessTemplate bt JOIN bt.supportedServiceTypes st " +
           "WHERE st = :serviceType AND bt.isDeleted = false AND bt.isActive = true " +
           "ORDER BY bt.displayOrder ASC")
    List<BusinessTemplate> findBySupportedServiceType(@Param("serviceType") String serviceType);

    /**
     * Find templates by multiple categories
     */
    @Query("SELECT bt FROM BusinessTemplate bt " +
           "WHERE bt.category IN :categories AND bt.isDeleted = false AND bt.isActive = true " +
           "ORDER BY bt.displayOrder ASC")
    List<BusinessTemplate> findByMultipleCategories(@Param("categories") List<String> categories);

    /**
     * Find templates with custom fields count
     */
    @Query("SELECT bt, COUNT(cf) as customFieldCount FROM BusinessTemplate bt " +
           "LEFT JOIN bt.customFields cf " +
           "WHERE bt.isDeleted = false " +
           "GROUP BY bt " +
           "HAVING (:minFields IS NULL OR COUNT(cf) >= :minFields) " +
           "AND (:maxFields IS NULL OR COUNT(cf) <= :maxFields) " +
           "ORDER BY bt.displayOrder ASC")
    Page<Object[]> findWithCustomFieldsCount(@Param("minFields") Integer minFields,
                                           @Param("maxFields") Integer maxFields,
                                           Pageable pageable);

    /**
     * Check if template has service template support
     */
    @Query("SELECT CASE WHEN COUNT(st) > 0 THEN true ELSE false END " +
           "FROM BusinessTemplate bt JOIN bt.supportedServiceTemplates st " +
           "WHERE bt.id = :templateId AND st = :serviceTemplateId")
    boolean hasServiceTemplateSupport(@Param("templateId") UUID templateId,
                                    @Param("serviceTemplateId") String serviceTemplateId);

    /**
     * Find templates requiring specific documents
     */
    @Query("SELECT bt FROM BusinessTemplate bt JOIN bt.requiredDocuments rd " +
           "WHERE rd IN :documentTypes AND bt.isDeleted = false AND bt.isActive = true " +
           "ORDER BY bt.displayOrder ASC")
    List<BusinessTemplate> findByRequiredDocuments(@Param("documentTypes") List<String> documentTypes);

    /**
     * Get template statistics by category
     */
    @Query("SELECT bt.category as category, " +
           "COUNT(bt) as total, " +
           "SUM(CASE WHEN bt.isActive = true THEN 1 ELSE 0 END) as active, " +
           "AVG(SIZE(bt.customFields)) as avgCustomFields " +
           "FROM BusinessTemplate bt " +
           "WHERE bt.isDeleted = false " +
           "GROUP BY bt.category " +
           "ORDER BY bt.category")
    List<Object[]> getTemplateStatisticsByCategory();

    /**
     * Find templates with localized content
     */
    @Query("SELECT bt FROM BusinessTemplate bt " +
           "WHERE bt.isDeleted = false " +
           "AND (SIZE(bt.nameTranslations) > 0 OR SIZE(bt.descriptionTranslations) > 0) " +
           "ORDER BY bt.displayOrder ASC")
    List<BusinessTemplate> findTemplatesWithTranslations();

    /**
     * Find templates by name pattern (case-insensitive)
     */
    @Query("SELECT bt FROM BusinessTemplate bt " +
           "WHERE bt.name LIKE CONCAT('%', :namePattern, '%') " +
           "AND bt.isDeleted = false " +
           "ORDER BY bt.displayOrder ASC")
    List<BusinessTemplate> findByNameContainingIgnoreCase(@Param("namePattern") String namePattern);

    /**
     * Count templates by multiple filters
     */
    @Query("SELECT COUNT(bt) FROM BusinessTemplate bt " +
           "WHERE (:category IS NULL OR bt.category = :category) " +
           "AND (:isActive IS NULL OR bt.isActive = :isActive) " +
           "AND (:hasCustomFields IS NULL OR " +
           "     (:hasCustomFields = true AND SIZE(bt.customFields) > 0) OR " +
           "     (:hasCustomFields = false AND SIZE(bt.customFields) = 0)) " +
           "AND bt.isDeleted = false")
    long countWithFilters(@Param("category") String category,
                         @Param("isActive") Boolean isActive,
                         @Param("hasCustomFields") Boolean hasCustomFields);

    /**
     * Find next display order for category
     */
    @Query("SELECT COALESCE(MAX(bt.displayOrder), 0) + 1 FROM BusinessTemplate bt " +
           "WHERE bt.category = :category AND bt.isDeleted = false")
    Integer findNextDisplayOrderForCategory(@Param("category") String category);

}