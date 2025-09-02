package com.parinaama.entities.user;

import com.parinaama.entities.base.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Permission entity for fine-grained access control
 */
@Entity
@Table(name = "permissions", schema = "auth_schema")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Permission extends BaseEntity {

    @NotBlank
    @Size(max = 100)
    @Column(name = "name", unique = true, nullable = false)
    private String name;

    @Size(max = 200)
    @Column(name = "description")
    private String description;

    @NotBlank
    @Size(max = 50)
    @Column(name = "resource", nullable = false)
    private String resource;

    @NotBlank
    @Size(max = 20)
    @Column(name = "action", nullable = false)
    private String action;

    @Enumerated(EnumType.STRING)
    @Column(name = "permission_type", nullable = false)
    private PermissionType permissionType;

    @Column(name = "is_system_permission")
    @Builder.Default
    private Boolean isSystemPermission = false;

    // Roles that have this permission
    @ManyToMany(mappedBy = "permissions", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Role> roles = new HashSet<>();

    public enum PermissionType {
        ADMIN,
        ENTERPRISE,
        SYSTEM
    }

    // Predefined system permissions
    
    // Admin permissions
    public static final String ADMIN_USER_READ = "admin:user:read";
    public static final String ADMIN_USER_WRITE = "admin:user:write";
    public static final String ADMIN_USER_DELETE = "admin:user:delete";
    public static final String ADMIN_TEMPLATE_READ = "admin:template:read";
    public static final String ADMIN_TEMPLATE_WRITE = "admin:template:write";
    public static final String ADMIN_TEMPLATE_DELETE = "admin:template:delete";
    public static final String ADMIN_REGISTRATION_READ = "admin:registration:read";
    public static final String ADMIN_REGISTRATION_APPROVE = "admin:registration:approve";
    public static final String ADMIN_REGISTRATION_REJECT = "admin:registration:reject";
    public static final String ADMIN_SYSTEM_CONFIG = "admin:system:config";

    // Enterprise permissions
    public static final String ENTERPRISE_PROFILE_READ = "enterprise:profile:read";
    public static final String ENTERPRISE_PROFILE_WRITE = "enterprise:profile:write";
    public static final String ENTERPRISE_REGISTRATION_READ = "enterprise:registration:read";
    public static final String ENTERPRISE_REGISTRATION_WRITE = "enterprise:registration:write";
    public static final String ENTERPRISE_DOCUMENT_READ = "enterprise:document:read";
    public static final String ENTERPRISE_DOCUMENT_WRITE = "enterprise:document:write";
    public static final String ENTERPRISE_BANKING_READ = "enterprise:banking:read";
    public static final String ENTERPRISE_BANKING_WRITE = "enterprise:banking:write";

    // System permissions
    public static final String SYSTEM_HEALTH_READ = "system:health:read";
    public static final String SYSTEM_METRICS_READ = "system:metrics:read";
}