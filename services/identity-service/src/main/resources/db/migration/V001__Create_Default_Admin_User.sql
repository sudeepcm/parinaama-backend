-- Migration: Create Default Platform Admin User
-- Version: V001
-- Description: Creates default admin user and roles for platform initialization

-- Create default roles with fixed UUIDs
INSERT INTO auth_schema.roles (id, name, description, role_type, is_system_role, is_deleted, created_at, updated_at, entity_version) VALUES
('f47ac10b-58cc-4372-a567-0e02b2c3d479', 'SUPER_ADMIN', 'Full platform administration access', 'SYSTEM', true, false, NOW(), NOW(), 1),
('f47ac10b-58cc-4372-a567-0e02b2c3d47a', 'ADMIN', 'Administrative access to manage users and templates', 'ADMIN', true, false, NOW(), NOW(), 1),
('f47ac10b-58cc-4372-a567-0e02b2c3d47b', 'ENTERPRISE_MANAGER', 'Management access to templates and users', 'ENTERPRISE', true, false, NOW(), NOW(), 1),
('f47ac10b-58cc-4372-a567-0e02b2c3d47c', 'ENTERPRISE_USER', 'Basic user access', 'ENTERPRISE', true, false, NOW(), NOW(), 1),
('f47ac10b-58cc-4372-a567-0e02b2c3d47d', 'POLICY_MANAGER', 'Policy management access', 'ADMIN', true, false, NOW(), NOW(), 1);

-- Create default platform admin user
-- Password: admin123 (hashed with BCrypt - $2a$10$...)
INSERT INTO auth_schema.users (
    id, 
    username, 
    email, 
    password_hash, 
    full_name, 
    mobile, 
    status,
    user_type,
    email_verified, 
    mobile_verified,
    failed_login_attempts,
    last_login_at,
    is_deleted,
    created_at, 
    updated_at,
    entity_version
) VALUES (
    'ca5fecb0-b052-4f11-8e31-498a56e5d177',
    'admin',
    'admin@parinaama.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMye/n.Y4sG7yXIqF8TgJ8Jl/KI8H7/mX.O', -- password: admin123
    'Platform Administrator',
    '+919876543210',
    'ACTIVE',
    'ADMIN',
    true,
    true,
    0,
    NOW(),
    false,
    NOW(),
    NOW(),
    1
);

-- Create additional demo users for testing
INSERT INTO auth_schema.users (
    id, 
    username, 
    email, 
    password_hash, 
    full_name, 
    mobile,
    status,
    user_type,
    email_verified, 
    mobile_verified,
    failed_login_attempts,
    is_deleted,
    created_at, 
    updated_at,
    entity_version
) VALUES 
(
    'ca5fecb0-b052-4f11-8e31-498a56e5d178',
    'admin_user',
    'admin.user@parinaama.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMye/n.Y4sG7yXIqF8TgJ8Jl/KI8H7/mX.O', -- password: admin123
    'Admin User',
    '+919876543211',
    'ACTIVE',
    'ADMIN',
    true,
    true,
    0,
    false,
    NOW(),
    NOW(),
    1
),
(
    'ca5fecb0-b052-4f11-8e31-498a56e5d179',
    'manager_user',
    'manager.user@parinaama.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMye/n.Y4sG7yXIqF8TgJ8Jl/KI8H7/mX.O', -- password: admin123
    'Manager User',
    '+919876543212',
    'ACTIVE',
    'ADMIN',
    true,
    true,
    0,
    false,
    NOW(),
    NOW(),
    1
),
(
    'ca5fecb0-b052-4f11-8e31-498a56e5d17a',
    'basic_user',
    'basic.user@parinaama.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMye/n.Y4sG7yXIqF8TgJ8Jl/KI8H7/mX.O', -- password: admin123
    'Basic User',
    '+919876543213',
    'ACTIVE',
    'ENTERPRISE',
    true,
    true,
    0,
    false,
    NOW(),
    NOW(),
    1
);

-- Create user_roles relationships
INSERT INTO auth_schema.user_roles (user_id, role_id) VALUES
-- Platform Admin gets ADMIN role (also has SUPER_ADMIN for full access)
('ca5fecb0-b052-4f11-8e31-498a56e5d177', 'f47ac10b-58cc-4372-a567-0e02b2c3d479'),
('ca5fecb0-b052-4f11-8e31-498a56e5d177', 'f47ac10b-58cc-4372-a567-0e02b2c3d47a'),
('ca5fecb0-b052-4f11-8e31-498a56e5d177', 'f47ac10b-58cc-4372-a567-0e02b2c3d47d'),
-- Admin User gets ADMIN role
('ca5fecb0-b052-4f11-8e31-498a56e5d178', 'f47ac10b-58cc-4372-a567-0e02b2c3d47a'),
-- Manager User gets ENTERPRISE_MANAGER role
('ca5fecb0-b052-4f11-8e31-498a56e5d179', 'f47ac10b-58cc-4372-a567-0e02b2c3d47b'),
-- Basic User gets ENTERPRISE_USER role
('ca5fecb0-b052-4f11-8e31-498a56e5d17a', 'f47ac10b-58cc-4372-a567-0e02b2c3d47c');

-- Migration completed: Default platform admin user and roles created with proper relationships
-- Platform Admin: admin / admin123
-- User ID: ca5fecb0-b052-4f11-8e31-498a56e5d177
-- Role: Platform Admin (f47ac10b-58cc-4372-a567-0e02b2c3d479)