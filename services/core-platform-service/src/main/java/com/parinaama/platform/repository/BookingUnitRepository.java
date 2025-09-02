package com.parinaama.platform.repository;

import com.parinaama.entities.servicetemplate.BookingUnit;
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
 * Booking Unit Repository
 */
@Repository
public interface BookingUnitRepository extends JpaRepository<BookingUnit, UUID> {

    /**
     * Find unit by ID excluding deleted
     */
    Optional<BookingUnit> findByIdAndIsDeletedFalse(UUID id);

    /**
     * Check if unit exists by name excluding deleted
     */
    boolean existsByNameAndIsDeletedFalse(String name);

    /**
     * Find units with filters and pagination
     */
    @Query(value = """
        SELECT * FROM core_schema.booking_units bu 
        WHERE bu.is_deleted = false 
        AND (:search IS NULL OR LOWER(CAST(bu.name AS TEXT)) LIKE LOWER(CONCAT('%', :search, '%')) 
            OR LOWER(CAST(bu.description AS TEXT)) LIKE LOWER(CONCAT('%', :search, '%')))
        AND (:unitType IS NULL OR bu.unit_type = :unitType)
        AND (:status IS NULL OR bu.status = CAST(:status AS TEXT))
        ORDER BY bu.created_at DESC
        """, nativeQuery = true)
    Page<BookingUnit> findUnitsWithFilters(
            @Param("search") String search,
            @Param("unitType") String unitType,
            @Param("status") String status,
            Pageable pageable);

    /**
     * Find active units
     */
    List<BookingUnit> findByStatusAndIsDeletedFalseOrderByNameAsc(BookingUnit.UnitStatus status);

    /**
     * Find units by type
     */
    List<BookingUnit> findByUnitTypeAndIsDeletedFalseOrderByNameAsc(String unitType);

    /**
     * Find all distinct unit types
     */
    @Query(value = "SELECT DISTINCT bu.unit_type FROM core_schema.booking_units bu WHERE bu.is_deleted = false ORDER BY bu.unit_type", nativeQuery = true)
    List<String> findDistinctUnitTypes();

    /**
     * Count units by status
     */
    @Query(value = "SELECT COUNT(bu.*) FROM core_schema.booking_units bu WHERE bu.status = CAST(:status AS TEXT) AND bu.is_deleted = false", nativeQuery = true)
    long countByStatus(@Param("status") String status);

    /**
     * Count units by type
     */
    @Query(value = "SELECT COUNT(bu.*) FROM core_schema.booking_units bu WHERE bu.unit_type = :unitType AND bu.is_deleted = false", nativeQuery = true)
    long countByUnitType(@Param("unitType") String unitType);


    /**
     * Find units created by user
     */
    @Query(value = "SELECT * FROM core_schema.booking_units bu WHERE bu.created_by = :userId AND bu.is_deleted = false ORDER BY bu.created_at DESC", nativeQuery = true)
    List<BookingUnit> findByCreatedBy(@Param("userId") String userId);
}