package com.parinaama.platform.repository;

import com.parinaama.entities.servicetemplate.ConsentLetterTemplate;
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
 * Consent Letter Template Repository
 */
@Repository
public interface ConsentLetterTemplateRepository extends JpaRepository<ConsentLetterTemplate, UUID> {

    /**
     * Find template by ID excluding deleted
     */
    Optional<ConsentLetterTemplate> findByIdAndIsDeletedFalse(UUID id);

    /**
     * Check if template exists by name excluding deleted
     */
    boolean existsByNameAndIsDeletedFalse(String name);

    /**
     * Find templates with filters and pagination
     */
    @Query(value = """
        SELECT * FROM core_schema.consent_letter_templates clt 
        WHERE clt.is_deleted = false 
        AND (:search IS NULL OR LOWER(CAST(clt.name AS TEXT)) LIKE LOWER(CONCAT('%', :search, '%')) 
            OR LOWER(CAST(clt.description AS TEXT)) LIKE LOWER(CONCAT('%', :search, '%')))
        AND (:templateType IS NULL OR clt.template_type = CAST(:templateType AS TEXT))
        AND (:language IS NULL OR clt.language = :language)
        AND (:status IS NULL OR clt.status = CAST(:status AS TEXT))
        ORDER BY clt.created_at DESC
        """, nativeQuery = true)
    Page<ConsentLetterTemplate> findTemplatesWithFilters(
            @Param("search") String search,
            @Param("templateType") String templateType,
            @Param("language") String language,
            @Param("status") String status,
            Pageable pageable);

    /**
     * Find active templates
     */
    List<ConsentLetterTemplate> findByStatusAndIsDeletedFalseOrderByNameAsc(ConsentLetterTemplate.TemplateStatus status);

    /**
     * Find templates by type
     */
    List<ConsentLetterTemplate> findByTemplateTypeAndIsDeletedFalseOrderByNameAsc(ConsentLetterTemplate.TemplateType templateType);

    /**
     * Find templates by language
     */
    List<ConsentLetterTemplate> findByLanguageAndIsDeletedFalseOrderByNameAsc(String language);

    /**
     * Find active templates by type and language
     */
    List<ConsentLetterTemplate> findByTemplateTypeAndLanguageAndStatusAndIsDeletedFalseOrderByNameAsc(
            ConsentLetterTemplate.TemplateType templateType, 
            String language, 
            ConsentLetterTemplate.TemplateStatus status);

    /**
     * Find all distinct languages
     */
    @Query(value = "SELECT DISTINCT clt.language FROM core_schema.consent_letter_templates clt WHERE clt.is_deleted = false ORDER BY clt.language", nativeQuery = true)
    List<String> findDistinctLanguages();

    /**
     * Count templates by type
     */
    @Query(value = "SELECT COUNT(clt.*) FROM core_schema.consent_letter_templates clt WHERE clt.template_type = CAST(:templateType AS TEXT) AND clt.is_deleted = false", nativeQuery = true)
    long countByTemplateType(@Param("templateType") String templateType);

    /**
     * Count templates by status
     */
    @Query(value = "SELECT COUNT(clt.*) FROM core_schema.consent_letter_templates clt WHERE clt.status = CAST(:status AS TEXT) AND clt.is_deleted = false", nativeQuery = true)
    long countByStatus(@Param("status") String status);

    /**
     * Count templates by language
     */
    @Query(value = "SELECT COUNT(clt.*) FROM core_schema.consent_letter_templates clt WHERE clt.language = :language AND clt.is_deleted = false", nativeQuery = true)
    long countByLanguage(@Param("language") String language);

    /**
     * Find templates requiring legal review
     * TODO: Fix JSONB queries - temporarily disabled
     */
    // @Query(...)
    // List<ConsentLetterTemplate> findTemplatesRequiringLegalReview();

    /**
     * Find templates by jurisdiction
     * TODO: Fix JSONB queries - temporarily disabled
     */
    // @Query(...)
    // List<ConsentLetterTemplate> findByJurisdiction(@Param("jurisdiction") String jurisdiction);

    /**
     * Find templates with OTP approval enabled
     * TODO: Fix JSONB queries - temporarily disabled
     */
    // @Query(...)
    // List<ConsentLetterTemplate> findTemplatesWithOtpApproval();

    /**
     * Get template statistics
     * TODO: Fix JSONB queries - temporarily disabled
     */
    // @Query(...)
    // java.util.Map<String, Object> getTemplateStatistics();

    /**
     * Find most used templates
     * TODO: Fix JSONB queries - temporarily disabled
     */
    // @Query(...)
    // List<ConsentLetterTemplate> findMostUsedTemplates(Pageable pageable);


    /**
     * Find system templates
     */
    // TODO: Fix JSONB queries - temporarily disabled
    // @Query(...)
    // List<ConsentLetterTemplate> findSystemTemplates();

    /**
     * Find templates with translations
     * TODO: Fix JSONB queries - temporarily disabled
     */
    // @Query(...)
    // List<ConsentLetterTemplate> findTemplatesWithTranslations();

    /**
     * Find templates applicable for specific services
     * TODO: Fix JSONB queries - temporarily disabled
     */
    // @Query(...)
    // List<ConsentLetterTemplate> findTemplatesForService(@Param("serviceType") String serviceType);

    /**
     * Find templates created by user
     */
    @Query(value = "SELECT * FROM core_schema.consent_letter_templates clt WHERE clt.created_by = :userId AND clt.is_deleted = false ORDER BY clt.created_at DESC", nativeQuery = true)
    List<ConsentLetterTemplate> findByCreatedBy(@Param("userId") String userId);
}