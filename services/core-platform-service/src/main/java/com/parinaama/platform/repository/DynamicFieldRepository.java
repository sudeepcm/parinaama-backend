package com.parinaama.platform.repository;

import com.parinaama.entities.servicetemplate.DynamicField;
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
 * Dynamic Field Repository
 */
@Repository
public interface DynamicFieldRepository extends JpaRepository<DynamicField, UUID> {

    /**
     * Find field by ID excluding deleted
     */
    Optional<DynamicField> findByIdAndIsDeletedFalse(UUID id);

    /**
     * Check if field exists by name excluding deleted
     */
    boolean existsByNameAndIsDeletedFalse(String name);

    /**
     * Find fields with filters and pagination
     */
    @Query(value = """
        SELECT * FROM core_schema.dynamic_fields df 
        WHERE df.is_deleted = false 
        AND (:search IS NULL OR LOWER(CAST(df.name AS TEXT)) LIKE LOWER(CONCAT('%', :search, '%')) 
            OR LOWER(CAST(df.label AS TEXT)) LIKE LOWER(CONCAT('%', :search, '%')))
        AND (:fieldType IS NULL OR df.field_type = CAST(:fieldType AS TEXT))
        AND (:groupId IS NULL OR df.group_id = :groupId)
        AND (:required IS NULL OR df.required = :required)
        ORDER BY df.display_order ASC, df.created_at DESC
        """, nativeQuery = true)
    Page<DynamicField> findFieldsWithFilters(
            @Param("search") String search,
            @Param("fieldType") String fieldType,
            @Param("groupId") String groupId,
            @Param("required") Boolean required,
            Pageable pageable);

    /**
     * Find fields by type
     */
    List<DynamicField> findByTypeAndIsDeletedFalseOrderByOrderAsc(DynamicField.FieldType fieldType);

    /**
     * Find fields by group
     */
    List<DynamicField> findByGroupIdAndIsDeletedFalseOrderByOrderAsc(String groupId);

    /**
     * Find required fields
     */
    List<DynamicField> findByRequiredTrueAndIsDeletedFalseOrderByOrderAsc();

    /**
     * Find all distinct groups
     */
    @Query(value = "SELECT DISTINCT df.group_id FROM core_schema.dynamic_fields df WHERE df.is_deleted = false AND df.group_id IS NOT NULL ORDER BY df.group_id", nativeQuery = true)
    List<String> findDistinctGroups();

    /**
     * Count fields by type
     */
    @Query(value = "SELECT COUNT(df.*) FROM core_schema.dynamic_fields df WHERE df.field_type = CAST(:fieldType AS TEXT) AND df.is_deleted = false", nativeQuery = true)
    long countByFieldType(@Param("fieldType") String fieldType);


    /**
     * Find fields with file upload support
     */
    @Query(value = """
        SELECT * FROM core_schema.dynamic_fields df 
        WHERE df.is_deleted = false 
        AND df.field_type IN ('FILE', 'IMAGE', 'DOCUMENT')
        ORDER BY df.display_order ASC
        """, nativeQuery = true)
    List<DynamicField> findFileUploadFields();


    /**
     * Find fields created by user
     */
    @Query(value = "SELECT * FROM core_schema.dynamic_fields df WHERE df.created_by = :userId AND df.is_deleted = false ORDER BY df.created_at DESC", nativeQuery = true)
    List<DynamicField> findByCreatedBy(@Param("userId") String userId);
}