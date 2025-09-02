package com.parinaama.entities.user;

import com.parinaama.entities.base.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Role entity for RBAC (Role-Based Access Control)
 */
@Entity
@Table(name = "roles", schema = "auth_schema")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Role extends BaseEntity {

    @NotBlank
    @Size(max = 50)
    @Column(name = "name", unique = true, nullable = false)
    private String name;

    @Size(max = 200)
    @Column(name = "description")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "role_type", nullable = false)
    private RoleType roleType;

    @Column(name = "is_system_role")
    @Builder.Default
    private Boolean isSystemRole = false;

    @Column(name = "tenant_id")
    private String tenantId;

    // Permissions relationship
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "role_permissions",
            schema = "auth_schema",
            joinColumns = @JoinColumn(name = "role_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    @Builder.Default
    private Set<Permission> permissions = new HashSet<>();

    // Users with this role
    @ManyToMany(mappedBy = "roles", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<User> users = new HashSet<>();

    public enum RoleType {
        ADMIN,
        ENTERPRISE,
        SYSTEM
    }

    // Predefined system roles
    public static final String SUPER_ADMIN = "SUPER_ADMIN";
    public static final String ADMIN = "ADMIN";
    public static final String ENTERPRISE_OWNER = "ENTERPRISE_OWNER";
    public static final String ENTERPRISE_MANAGER = "ENTERPRISE_MANAGER";
    public static final String ENTERPRISE_USER = "ENTERPRISE_USER";
}