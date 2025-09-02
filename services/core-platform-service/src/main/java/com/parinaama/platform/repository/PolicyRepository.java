package com.parinaama.platform.repository;

import com.parinaama.entities.servicetemplate.Policy;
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
 * Policy Repository
 */
@Repository
public interface PolicyRepository extends JpaRepository<Policy, UUID> {

    /**
     * Find policy by ID excluding deleted
     */
    Optional<Policy> findByIdAndIsDeletedFalse(UUID id);

    /**
     * Check if policy exists by name excluding deleted
     */
    boolean existsByNameAndIsDeletedFalse(String name);

    /**
     * Find policies with filters and pagination
     */
    @Query(value = """
        SELECT * FROM core_schema.policies p 
        WHERE p.is_deleted = false 
        AND (:search IS NULL OR LOWER(CAST(p.name AS TEXT)) LIKE LOWER(CONCAT('%', :search, '%')) 
            OR LOWER(CAST(p.description AS TEXT)) LIKE LOWER(CONCAT('%', :search, '%')))
        AND (:policyType IS NULL OR p.policy_type = CAST(:policyType AS TEXT))
        AND (:enabled IS NULL OR ((:enabled = true AND p.status = 'ACTIVE') OR (:enabled = false AND p.status != 'ACTIVE')))
        ORDER BY p.created_at DESC
        """, nativeQuery = true)
    Page<Policy> findPoliciesWithFilters(
            @Param("search") String search,
            @Param("policyType") String policyType,
            @Param("enabled") Boolean enabled,
            Pageable pageable);

    /**
     * Find enabled policies
     */
    @Query(value = """
        SELECT * FROM core_schema.policies p 
        WHERE p.is_deleted = false 
        AND ((:enabled = true AND p.status = 'ACTIVE') OR (:enabled = false AND p.status != 'ACTIVE'))
        ORDER BY p.name ASC
        """, nativeQuery = true)
    List<Policy> findByEnabledAndIsDeletedFalseOrderByNameAsc(@Param("enabled") Boolean enabled);

    /**
     * Find policies by type
     */
    List<Policy> findByTypeAndIsDeletedFalseOrderByNameAsc(Policy.PolicyType type);

    /**
     * Find enabled policies by type
     */
    @Query(value = """
        SELECT * FROM core_schema.policies p 
        WHERE p.is_deleted = false 
        AND p.policy_type = CAST(:type AS TEXT)
        AND ((:enabled = true AND p.status = 'ACTIVE') OR (:enabled = false AND p.status != 'ACTIVE'))
        ORDER BY p.name ASC
        """, nativeQuery = true)
    List<Policy> findByTypeAndEnabledAndIsDeletedFalseOrderByNameAsc(
            @Param("type") Policy.PolicyType type, @Param("enabled") Boolean enabled);

    /**
     * Count policies by type
     */
    @Query(value = "SELECT COUNT(p.*) FROM core_schema.policies p WHERE p.policy_type = CAST(:type AS TEXT) AND p.is_deleted = false", nativeQuery = true)
    long countByType(@Param("type") String type);

    /**
     * Count enabled policies
     */
    @Query(value = "SELECT COUNT(p.*) FROM core_schema.policies p WHERE ((:enabled = true AND p.status = 'ACTIVE') OR (:enabled = false AND p.status != 'ACTIVE')) AND p.is_deleted = false", nativeQuery = true)
    long countByEnabled(@Param("enabled") Boolean enabled);


    /**
     * Get policy statistics
     */
    @Query(value = """
        SELECT 
            COUNT(p.*) as totalPolicies,
            SUM(CASE WHEN p.status = 'ACTIVE' THEN 1 ELSE 0 END) as enabledPolicies,
            SUM(CASE WHEN p.policy_type = 'CANCELLATION' THEN 1 ELSE 0 END) as cancellationPolicies,
            SUM(CASE WHEN p.policy_type = 'FULFILLMENT' THEN 1 ELSE 0 END) as fulfillmentPolicies
        FROM core_schema.policies p 
        WHERE p.is_deleted = false
        """, nativeQuery = true)
    Object[] getPolicyStatistics();


    /**
     * Find policies created by user
     */
    @Query(value = "SELECT * FROM core_schema.policies p WHERE p.created_by = :userId AND p.is_deleted = false ORDER BY p.created_at DESC", nativeQuery = true)
    List<Policy> findByCreatedBy(@Param("userId") String userId);
}