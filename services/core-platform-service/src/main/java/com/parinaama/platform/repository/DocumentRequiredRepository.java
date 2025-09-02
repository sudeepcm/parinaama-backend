package com.parinaama.platform.repository;

import com.parinaama.entities.servicetemplate.DocumentRequired;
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
 * Document Required Repository
 */
@Repository
public interface DocumentRequiredRepository extends JpaRepository<DocumentRequired, UUID> {

    /**
     * Find document by ID excluding deleted
     */
    Optional<DocumentRequired> findByIdAndIsDeletedFalse(UUID id);

    /**
     * Check if document exists by name excluding deleted
     */
    boolean existsByNameAndIsDeletedFalse(String name);

    /**
     * Find documents with filters and pagination
     */
    @Query(value = """
        SELECT * FROM core_schema.document_required dr 
        WHERE dr.is_deleted = false 
        AND (:search IS NULL OR LOWER(CAST(dr.name AS TEXT)) LIKE LOWER(CONCAT('%', :search, '%')) 
            OR LOWER(CAST(dr.description AS TEXT)) LIKE LOWER(CONCAT('%', :search, '%')))
        AND (:documentType IS NULL OR dr.document_type = CAST(:documentType AS TEXT))
        AND (:required IS NULL OR dr.required = :required)
        AND (:category IS NULL OR dr.category = CAST(:category AS TEXT))
        ORDER BY dr.created_at DESC
        """, nativeQuery = true)
    Page<DocumentRequired> findDocumentsWithFilters(
            @Param("search") String search,
            @Param("documentType") String documentType,
            @Param("required") Boolean required,
            @Param("category") String category,
            Pageable pageable);

    /**
     * Find required documents
     */
    List<DocumentRequired> findByRequiredTrueAndIsDeletedFalseOrderByNameAsc();

    /**
     * Find documents by type
     */
    List<DocumentRequired> findByDocumentTypeAndIsDeletedFalseOrderByNameAsc(DocumentRequired.DocumentType documentType);

    /**
     * Find documents by category
     */
    List<DocumentRequired> findByCategoryAndIsDeletedFalseOrderByNameAsc(DocumentRequired.DocumentCategory category);

    /**
     * Find all distinct document types
     */
    @Query(value = "SELECT DISTINCT dr.document_type FROM core_schema.document_required dr WHERE dr.is_deleted = false ORDER BY dr.document_type", nativeQuery = true)
    List<String> findDistinctDocumentTypes();

    /**
     * Find all distinct categories
     */
    @Query(value = "SELECT DISTINCT dr.category FROM core_schema.document_required dr WHERE dr.is_deleted = false ORDER BY dr.category", nativeQuery = true)
    List<String> findDistinctCategories();

    /**
     * Count documents by type
     */
    @Query(value = "SELECT COUNT(dr.*) FROM core_schema.document_required dr WHERE dr.document_type = CAST(:documentType AS TEXT) AND dr.is_deleted = false", nativeQuery = true)
    long countByDocumentType(@Param("documentType") String documentType);

    /**
     * Count required documents
     */
    @Query(value = "SELECT COUNT(dr.*) FROM core_schema.document_required dr WHERE dr.required = true AND dr.is_deleted = false", nativeQuery = true)
    long countRequiredDocuments();


    /**
     * Get document statistics
     */
    @Query(value = """
        SELECT 
            COUNT(dr.*) as totalDocuments,
            SUM(CASE WHEN dr.required = true THEN 1 ELSE 0 END) as requiredDocuments,
            SUM(CASE WHEN dr.document_type = 'IDENTITY' THEN 1 ELSE 0 END) as identityDocuments,
            SUM(CASE WHEN dr.document_type = 'ADDRESS' THEN 1 ELSE 0 END) as addressDocuments,
            SUM(CASE WHEN dr.document_type = 'BUSINESS' THEN 1 ELSE 0 END) as businessDocuments,
            SUM(CASE WHEN dr.document_type = 'FINANCIAL' THEN 1 ELSE 0 END) as financialDocuments
        FROM core_schema.document_required dr 
        WHERE dr.is_deleted = false
        """, nativeQuery = true)
    Object[] getDocumentStatistics();


    /**
     * Find documents created by user
     */
    @Query(value = "SELECT * FROM core_schema.document_required dr WHERE dr.created_by = :userId AND dr.is_deleted = false ORDER BY dr.created_at DESC", nativeQuery = true)
    List<DocumentRequired> findByCreatedBy(@Param("userId") String userId);
}