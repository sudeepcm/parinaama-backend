package com.parinaama.platform.repository;

import com.parinaama.entities.servicetemplate.ServiceTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Service Template Repository
 */
@Repository
public interface ServiceTemplateRepository extends JpaRepository<ServiceTemplate, UUID> {

    /**
     * Find template by ID excluding deleted
     */
    Optional<ServiceTemplate> findByIdAndIsDeletedFalse(UUID id);

    /**
     * Check if template exists by name excluding deleted
     */
    boolean existsByNameAndIsDeletedFalse(String name);

    /**
     * Find templates with filters and pagination
     */
    @Query(value = """
        SELECT * FROM core_schema.service_templates st 
        WHERE st.is_deleted = false 
        AND (:search IS NULL OR LOWER(CAST(st.name AS TEXT)) LIKE LOWER(CONCAT('%', :search, '%')) 
            OR LOWER(CAST(st.description AS TEXT)) LIKE LOWER(CONCAT('%', :search, '%')))
        AND (:status IS NULL OR st.status = CAST(:status AS TEXT))
        AND (:version IS NULL OR st.template_version = :version)
        ORDER BY st.created_at DESC
        """, nativeQuery = true)
    Page<ServiceTemplate> findTemplatesWithFilters(
            @Param("search") String search,
            @Param("status") String status,
            @Param("version") String version,
            Pageable pageable);

    /**
     * Find active templates
     */
    @Query(value = """
        SELECT * FROM core_schema.service_templates st 
        WHERE st.is_deleted = false 
        AND st.status = 'ACTIVE'
        ORDER BY st.name ASC
        """, nativeQuery = true)
    List<ServiceTemplate> findActiveTemplates();

    /**
     * Find templates by status
     */
    List<ServiceTemplate> findByStatusAndIsDeletedFalseOrderByCreatedAtDesc(ServiceTemplate.TemplateStatus status);

    /**
     * Count templates by status
     */
    @Query("SELECT COUNT(st) FROM ServiceTemplate st WHERE st.status = :status AND st.isDeleted = false")
    long countByStatus(@Param("status") ServiceTemplate.TemplateStatus status);


    /**
     * Find templates that reference a specific policy
     */
    @Query(value = """
        SELECT * FROM core_schema.service_templates st 
        WHERE st.is_deleted = false 
        AND (st.cancellation_policy_id = :policyId OR st.fulfillment_policy_id = :policyId)
        """, nativeQuery = true)
    List<ServiceTemplate> findByPolicy(@Param("policyId") String policyId);


    /**
     * Find templates that reference a specific consent letter
     */
    List<ServiceTemplate> findByConsentLetterTemplateAndIsDeletedFalse(String consentLetterTemplateId);


    /**
     * Get template analytics data
     */
    @Query(value = """
        SELECT 
            COUNT(st.*) as totalTemplates,
            SUM(CASE WHEN st.status = 'ACTIVE' THEN 1 ELSE 0 END) as activeTemplates,
            SUM(CASE WHEN st.status = 'DRAFT' THEN 1 ELSE 0 END) as draftTemplates,
            SUM(CASE WHEN st.status = 'ARCHIVED' THEN 1 ELSE 0 END) as archivedTemplates
        FROM core_schema.service_templates st 
        WHERE st.is_deleted = false
        """, nativeQuery = true)
    Object[] getTemplateAnalytics();

    /**
     * Find templates by created by user
     */
    @Query(value = "SELECT * FROM core_schema.service_templates st WHERE st.created_by = :userId AND st.is_deleted = false ORDER BY st.created_at DESC", nativeQuery = true)
    List<ServiceTemplate> findByCreatedBy(@Param("userId") String userId);
}