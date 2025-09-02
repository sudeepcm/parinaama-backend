package com.parinaama.platform.repository;

import com.parinaama.entities.servicetemplate.ServiceProperty;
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
 * Service Property Repository
 */
@Repository
public interface ServicePropertyRepository extends JpaRepository<ServiceProperty, UUID> {

    /**
     * Find property by ID excluding deleted
     */
    Optional<ServiceProperty> findByIdAndIsDeletedFalse(UUID id);

    /**
     * Check if property exists by name excluding deleted
     */
    boolean existsByNameAndIsDeletedFalse(String name);

    /**
     * Find properties with filters and pagination
     */
    @Query(value = """
        SELECT * FROM core_schema.service_properties sp 
        WHERE sp.is_deleted = false 
        AND (:search IS NULL OR LOWER(CAST(sp.name AS TEXT)) LIKE LOWER(CONCAT('%', :search, '%')) 
            OR LOWER(CAST(sp.label AS TEXT)) LIKE LOWER(CONCAT('%', :search, '%')))
        AND (:propertyType IS NULL OR sp.property_type = CAST(:propertyType AS TEXT))
        AND (:category IS NULL OR sp.category = CAST(:category AS TEXT))
        AND (:status IS NULL OR sp.status = CAST(:status AS TEXT))
        AND (:required IS NULL OR sp.required = :required)
        ORDER BY sp.display_order ASC, sp.created_at DESC
        """, nativeQuery = true)
    Page<ServiceProperty> findPropertiesWithFilters(
            @Param("search") String search,
            @Param("propertyType") String propertyType,
            @Param("category") String category,
            @Param("status") String status,
            @Param("required") Boolean required,
            Pageable pageable);

    /**
     * Find active properties
     */
    List<ServiceProperty> findByStatusAndIsDeletedFalseOrderByOrderAsc(ServiceProperty.PropertyStatus status);

    /**
     * Find properties by type
     */
    List<ServiceProperty> findByPropertyTypeAndIsDeletedFalseOrderByOrderAsc(ServiceProperty.PropertyType propertyType);

    /**
     * Find properties by category
     */
    List<ServiceProperty> findByCategoryAndIsDeletedFalseOrderByOrderAsc(ServiceProperty.PropertyCategory category);

    /**
     * Find active properties by category
     */
    List<ServiceProperty> findByCategoryAndStatusAndIsDeletedFalseOrderByOrderAsc(
            ServiceProperty.PropertyCategory category, ServiceProperty.PropertyStatus status);

    /**
     * Find required properties
     */
    List<ServiceProperty> findByRequiredTrueAndIsDeletedFalseOrderByOrderAsc();

    /**
     * Find all distinct categories
     */
    @Query(value = "SELECT DISTINCT sp.category FROM core_schema.service_properties sp WHERE sp.is_deleted = false ORDER BY sp.category", nativeQuery = true)
    List<String> findDistinctCategories();

    /**
     * Find all distinct property types
     */
    @Query(value = "SELECT DISTINCT sp.property_type FROM core_schema.service_properties sp WHERE sp.is_deleted = false ORDER BY sp.property_type", nativeQuery = true)
    List<String> findDistinctPropertyTypes();

    /**
     * Count properties by type
     */
    @Query(value = "SELECT COUNT(sp.*) FROM core_schema.service_properties sp WHERE sp.property_type = CAST(:propertyType AS TEXT) AND sp.is_deleted = false", nativeQuery = true)
    long countByPropertyType(@Param("propertyType") String propertyType);

    /**
     * Count properties by category
     */
    @Query(value = "SELECT COUNT(sp.*) FROM core_schema.service_properties sp WHERE sp.category = CAST(:category AS TEXT) AND sp.is_deleted = false", nativeQuery = true)
    long countByCategory(@Param("category") String category);

    /**
     * Count properties by status
     */
    @Query(value = "SELECT COUNT(sp.*) FROM core_schema.service_properties sp WHERE sp.status = CAST(:status AS TEXT) AND sp.is_deleted = false", nativeQuery = true)
    long countByStatus(@Param("status") String status);

    /**
     * Find properties with conditional logic
     * TODO: Fix JSONB queries - temporarily disabled
     */
    // @Query(...)
    // List<ServiceProperty> findPropertiesWithConditionalLogic();

    /**
     * Find template properties (reusable templates)
     */
    @Query(value = """
        SELECT * FROM core_schema.service_properties sp 
        WHERE sp.is_deleted = false 
        AND sp.status = 'ACTIVE'
        ORDER BY sp.name ASC
        """, nativeQuery = true)
    List<ServiceProperty> findTemplateProperties();

    /**
     * Find template properties by category
     * TODO: Fix JSONB queries - temporarily disabled
     */
    // @Query(...)
    // List<ServiceProperty> findTemplatePropertiesByCategory(@Param("category") ServiceProperty.PropertyCategory category);

    /**
     * Get property statistics
     * TODO: Fix JSONB queries - temporarily disabled
     */
    // @Query(...)
    // java.util.Map<String, Object> getPropertyStatistics();

    /**
     * Find most used properties
     * TODO: Fix JSONB queries - temporarily disabled
     */
    // @Query(...)
    // List<ServiceProperty> findMostUsedProperties(Pageable pageable);

    /**
     * Find highest rated properties
     * TODO: Fix JSONB queries - temporarily disabled
     */
    // @Query(...)
    // List<ServiceProperty> findHighestRatedProperties(Pageable pageable);

    /**
     * Find system properties
     * TODO: Fix JSONB queries - temporarily disabled
     */
    // @Query(...)
    // List<ServiceProperty> findSystemProperties();

    /**
     * Find properties with translations
     * TODO: Fix JSONB queries - temporarily disabled
     */
    // @Query(...)
    // List<ServiceProperty> findPropertiesWithTranslations();

    /**
     * Find properties by visibility
     * TODO: Fix JSONB queries - temporarily disabled
     */
    // @Query(...)
    // List<ServiceProperty> findByVisibility(@Param("visibility") String visibility);

    /**
     * Find properties created by user
     */
    @Query(value = "SELECT * FROM core_schema.service_properties sp WHERE sp.created_by = :userId AND sp.is_deleted = false ORDER BY sp.created_at DESC", nativeQuery = true)
    List<ServiceProperty> findByCreatedBy(@Param("userId") String userId);
}