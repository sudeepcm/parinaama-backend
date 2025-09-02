package com.parinaama.platform.repository;

import com.parinaama.entities.template.BusinessCategory;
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
 * Repository for BusinessCategory entity operations
 */
@Repository
public interface BusinessCategoryRepository extends JpaRepository<BusinessCategory, UUID> {

    /**
     * Find all active business categories
     */
    @Query("SELECT bc FROM BusinessCategory bc WHERE bc.isDeleted = false AND bc.isActive = true ORDER BY bc.displayOrder ASC, bc.name ASC")
    List<BusinessCategory> findAllActive();

    /**
     * Find all business categories with pagination
     */
    @Query("SELECT bc FROM BusinessCategory bc WHERE bc.isDeleted = false")
    Page<BusinessCategory> findAllNotDeleted(Pageable pageable);

    /**
     * Find business category by code
     */
    @Query("SELECT bc FROM BusinessCategory bc WHERE bc.code = :code AND bc.isDeleted = false")
    Optional<BusinessCategory> findByCode(@Param("code") String code);

    /**
     * Find active business category by code
     */
    @Query("SELECT bc FROM BusinessCategory bc WHERE bc.code = :code AND bc.isDeleted = false AND bc.isActive = true")
    Optional<BusinessCategory> findActiveByCode(@Param("code") String code);

    /**
     * Search business categories by name
     */
    @Query("SELECT bc FROM BusinessCategory bc WHERE bc.isDeleted = false AND " +
           "(LOWER(bc.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(bc.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<BusinessCategory> searchByName(@Param("search") String search);

    /**
     * Check if code exists (for validation)
     */
    @Query("SELECT CASE WHEN COUNT(bc) > 0 THEN true ELSE false END FROM BusinessCategory bc " +
           "WHERE bc.code = :code AND bc.isDeleted = false AND (:excludeId IS NULL OR bc.id != :excludeId)")
    boolean existsByCodeExcludingId(@Param("code") String code, @Param("excludeId") UUID excludeId);

    /**
     * Count active categories
     */
    @Query("SELECT COUNT(bc) FROM BusinessCategory bc WHERE bc.isDeleted = false AND bc.isActive = true")
    long countActive();
}