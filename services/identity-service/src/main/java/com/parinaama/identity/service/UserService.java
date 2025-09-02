package com.parinaama.identity.service;

import com.parinaama.common.exception.BusinessException;
import com.parinaama.entities.user.Permission;
import com.parinaama.entities.user.Role;
import com.parinaama.entities.user.User;
import com.parinaama.identity.dto.RegisterRequest;
import com.parinaama.identity.dto.UserDto;
import com.parinaama.identity.repository.RoleRepository;
import com.parinaama.identity.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * User management service
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Register a new user
     */
    @Transactional
    public UserDto registerUser(RegisterRequest request) {
        log.info("Registering new user: {}", request.getUsername());

        // Validate uniqueness
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException.DuplicateRegistrationException(request.getUsername(), "username");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException.DuplicateRegistrationException(request.getEmail(), "email");
        }

        // Validate terms acceptance for enterprise users
        if (request.getUserType() == User.UserType.ENTERPRISE && !request.getTermsAccepted()) {
            throw new BusinessException("TERMS_NOT_ACCEPTED", 
                "Terms and conditions must be accepted", 
                "Please accept the terms and conditions to proceed.");
        }

        // Create user entity
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .mobile(request.getMobile())
                .whatsapp(request.getWhatsapp())
                .userType(request.getUserType())
                .status(User.UserStatus.ACTIVE)
                .tenantId(request.getTenantId())
                .preferredLanguage(request.getPreferredLanguage())
                .emailVerified(false)
                .mobileVerified(false)
                .failedLoginAttempts(0)
                .build();

        // Assign default role based on user type
        assignDefaultRole(user, request.getUserType());

        user = userRepository.save(user);
        log.info("User registered successfully: {}", user.getUsername());

        return mapToDto(user);
    }

    /**
     * Get user by ID
     */
    public Optional<UserDto> getUserById(UUID id) {
        return userRepository.findById(id)
                .map(this::mapToDto);
    }

    /**
     * Get user by username
     */
    public Optional<UserDto> getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .map(this::mapToDto);
    }

    /**
     * Get user by email
     */
    public Optional<UserDto> getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(this::mapToDto);
    }

    /**
     * Get all users with pagination
     */
    public Page<UserDto> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable)
                .map(this::mapToDto);
    }

    /**
     * Get users by type with pagination
     */
    public Page<UserDto> getUsersByType(User.UserType userType, Pageable pageable) {
        return userRepository.findByUserTypeAndStatus(userType, User.UserStatus.ACTIVE, pageable)
                .map(this::mapToDto);
    }

    /**
     * Search users by type and search term
     */
    public Page<UserDto> searchUsers(User.UserType userType, String search, Pageable pageable) {
        if (search == null || search.trim().isEmpty()) {
            return getUsersByType(userType, pageable);
        }
        
        return userRepository.findByUserTypeAndSearch(userType, search.trim(), pageable)
                .map(this::mapToDto);
    }

    /**
     * Get users by tenant
     */
    public Page<UserDto> getUsersByTenant(String tenantId, User.UserType userType, Pageable pageable) {
        return userRepository.findByTenantIdAndUserType(tenantId, userType, pageable)
                .map(this::mapToDto);
    }

    /**
     * Update user status
     */
    @Transactional
    public UserDto updateUserStatus(UUID userId, User.UserStatus status) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException.UserNotFoundException(userId.toString()));

        user.setStatus(status);
        user = userRepository.save(user);

        log.info("User status updated: {} -> {}", user.getUsername(), status);
        return mapToDto(user);
    }

    /**
     * Update user profile
     */
    @Transactional
    public UserDto updateUserProfile(UUID userId, UserDto userDto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException.UserNotFoundException(userId.toString()));

        // Update allowed fields
        if (userDto.getFullName() != null) {
            user.setFullName(userDto.getFullName());
        }
        if (userDto.getMobile() != null) {
            user.setMobile(userDto.getMobile());
        }
        if (userDto.getWhatsapp() != null) {
            user.setWhatsapp(userDto.getWhatsapp());
        }
        if (userDto.getPreferredLanguage() != null) {
            user.setPreferredLanguage(userDto.getPreferredLanguage());
        }

        user = userRepository.save(user);
        log.info("User profile updated: {}", user.getUsername());

        return mapToDto(user);
    }

    /**
     * Delete user (soft delete by setting status to INACTIVE)
     */
    @Transactional
    public void deleteUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException.UserNotFoundException(userId.toString()));

        user.setStatus(User.UserStatus.INACTIVE);
        userRepository.save(user);

        log.info("User soft deleted: {}", user.getUsername());
    }

    /**
     * Assign default role based on user type
     */
    private void assignDefaultRole(User user, User.UserType userType) {
        String defaultRoleName;
        switch (userType) {
            case ADMIN:
                defaultRoleName = Role.ADMIN;
                break;
            case ENTERPRISE:
                defaultRoleName = Role.ENTERPRISE_USER;
                break;
            case SYSTEM:
                defaultRoleName = Role.SUPER_ADMIN;
                break;
            default:
                defaultRoleName = Role.ENTERPRISE_USER;
        }

        Optional<Role> defaultRole = roleRepository.findByName(defaultRoleName);
        if (defaultRole.isPresent()) {
            user.getRoles().add(defaultRole.get());
        } else {
            log.warn("Default role not found: {}", defaultRoleName);
        }
    }

    /**
     * Map User entity to UserDto
     */
    public UserDto mapToDto(User user) {
        List<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toList());

        List<String> permissions = user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(Permission::getName)
                .distinct()
                .collect(Collectors.toList());

        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .mobile(user.getMobile())
                .whatsapp(user.getWhatsapp())
                .userType(user.getUserType())
                .status(user.getStatus())
                .tenantId(user.getTenantId())
                .preferredLanguage(user.getPreferredLanguage())
                .emailVerified(user.getEmailVerified())
                .mobileVerified(user.getMobileVerified())
                .lastLoginAt(user.getLastLoginAt())
                .roles(roles)
                .permissions(permissions)
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
    
    /**
     * Create default admin user for testing/debugging
     */
    @Transactional
    public UserDto createAdminUser() {
        log.info("Creating default admin user");
        
        // Check if admin user already exists
        if (userRepository.existsByEmail("admin@parinaama.com")) {
            log.warn("Admin user already exists");
            throw new BusinessException.DuplicateRegistrationException("admin@parinaama.com", "email");
        }
        
        User adminUser = new User();
        adminUser.setUsername("admin");
        adminUser.setEmail("admin@parinaama.com");
        adminUser.setFullName("Platform Administrator");
        
        // Use BCrypt to encode the password "admin123"
        String encodedPassword = passwordEncoder.encode("admin123");
        log.debug("Creating admin user with password hash: {}", encodedPassword);
        adminUser.setPasswordHash(encodedPassword);
        
        adminUser.setUserType(User.UserType.ADMIN);
        adminUser.setStatus(User.UserStatus.ACTIVE);
        adminUser.setEmailVerified(true);
        adminUser.setMobileVerified(true);
        adminUser.setFailedLoginAttempts(0);
        adminUser.setPreferredLanguage("en");
        
        // Try to assign ADMIN role to admin user, but don't fail if role doesn't exist
        try {
            assignDefaultRole(adminUser, User.UserType.ADMIN);
            log.info("Successfully assigned ADMIN role to admin user");
        } catch (Exception e) {
            log.warn("Failed to assign ADMIN role to admin user (role may not exist in database): {}", e.getMessage());
            // Create a manual ADMIN role assignment if the role exists
            Optional<Role> adminRole = roleRepository.findByName(Role.ADMIN);
            if (adminRole.isPresent()) {
                adminUser.getRoles().add(adminRole.get());
                log.info("Manually assigned ADMIN role to admin user");
            } else {
                log.error("ADMIN role does not exist in database. Admin user will have no roles assigned.");
            }
        }
        
        adminUser = userRepository.save(adminUser);
        log.info("Default admin user created successfully with ID: {} and roles: {}", 
            adminUser.getId(), adminUser.getRoles().stream().map(role -> role.getName()).toList());
        
        return mapToDto(adminUser);
    }

    /**
     * Fix admin user roles by creating roles if needed and assigning them
     */
    @Transactional
    public UserDto fixAdminUserRoles() {
        log.info("Fixing admin user roles");
        
        // Find the admin user
        User adminUser = userRepository.findByEmail("admin@parinaama.com")
                .orElseThrow(() -> new BusinessException.UserNotFoundException("admin@parinaama.com"));
        
        log.info("Found admin user: {} with current roles: {}", 
            adminUser.getUsername(), adminUser.getRoles().stream().map(Role::getName).toList());
        
        // Create ADMIN role if it doesn't exist
        Role adminRole = roleRepository.findByName(Role.ADMIN)
            .orElseGet(() -> {
                log.info("Creating ADMIN role as it doesn't exist");
                Role newAdminRole = Role.builder()
                    .name(Role.ADMIN)
                    .description("Administrative access to manage users and templates")
                    .roleType(Role.RoleType.ADMIN)
                    .isSystemRole(true)
                    .build();
                return roleRepository.save(newAdminRole);
            });
        
        // Create POLICY_MANAGER role if it doesn't exist
        Role policyManagerRole = roleRepository.findByName("POLICY_MANAGER")
            .orElseGet(() -> {
                log.info("Creating POLICY_MANAGER role as it doesn't exist");
                Role newPolicyManagerRole = Role.builder()
                    .name("POLICY_MANAGER")
                    .description("Policy management access")
                    .roleType(Role.RoleType.ADMIN)
                    .isSystemRole(true)
                    .build();
                return roleRepository.save(newPolicyManagerRole);
            });
        
        // Clear existing roles and assign new ones
        adminUser.getRoles().clear();
        adminUser.getRoles().add(adminRole);
        adminUser.getRoles().add(policyManagerRole);
        
        adminUser = userRepository.save(adminUser);
        log.info("Admin user roles fixed. New roles: {}", 
            adminUser.getRoles().stream().map(Role::getName).toList());
        
        return mapToDto(adminUser);
    }
}