package com.parinaama.identity.repository;

import com.parinaama.entities.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for User entity
 */
@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByUsername(String username);
    
    Optional<User> findByEmail(String email);
    
    Optional<User> findByUsernameOrEmail(String username, String email);
    
    boolean existsByUsername(String username);
    
    boolean existsByEmail(String email);
    
    List<User> findByUserType(User.UserType userType);
    
    List<User> findByStatus(User.UserStatus status);
    
    List<User> findByTenantId(String tenantId);
    
    Page<User> findByUserTypeAndStatus(User.UserType userType, User.UserStatus status, Pageable pageable);
    
    Page<User> findByTenantIdAndUserType(String tenantId, User.UserType userType, Pageable pageable);
    
    @Query("SELECT u FROM User u WHERE u.userType = :userType AND " +
           "(LOWER(u.username) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(u.fullName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<User> findByUserTypeAndSearch(@Param("userType") User.UserType userType, 
                                       @Param("search") String search, 
                                       Pageable pageable);
    
    @Query("SELECT u FROM User u WHERE u.tenantId = :tenantId AND " +
           "(LOWER(u.username) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(u.fullName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<User> findByTenantIdAndSearch(@Param("tenantId") String tenantId, 
                                       @Param("search") String search, 
                                       Pageable pageable);
    
    List<User> findByAccountLockedUntilBefore(LocalDateTime dateTime);
    
    List<User> findByLastLoginAtBefore(LocalDateTime dateTime);
    
    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = :roleName")
    List<User> findByRoleName(@Param("roleName") String roleName);
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.userType = :userType AND u.status = :status")
    long countByUserTypeAndStatus(@Param("userType") User.UserType userType, 
                                  @Param("status") User.UserStatus status);
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.tenantId = :tenantId")
    long countByTenantId(@Param("tenantId") String tenantId);
}