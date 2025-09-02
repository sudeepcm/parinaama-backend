package com.parinaama.identity.repository;

import com.parinaama.entities.user.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Role entity
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, UUID> {

    Optional<Role> findByName(String name);
    
    List<Role> findByRoleType(Role.RoleType roleType);
    
    List<Role> findByTenantId(String tenantId);
    
    List<Role> findByIsSystemRole(Boolean isSystemRole);
    
    List<Role> findByRoleTypeAndTenantId(Role.RoleType roleType, String tenantId);
    
    boolean existsByName(String name);
    
    @Query("SELECT r FROM Role r JOIN r.users u WHERE u.id = :userId")
    List<Role> findByUserId(@Param("userId") UUID userId);
    
    @Query("SELECT r FROM Role r JOIN r.permissions p WHERE p.name = :permissionName")
    List<Role> findByPermissionName(@Param("permissionName") String permissionName);
    
    @Query("SELECT COUNT(r) FROM Role r WHERE r.roleType = :roleType")
    long countByRoleType(@Param("roleType") Role.RoleType roleType);
}