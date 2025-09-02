-- Migration: Fix Admin User Roles Assignment
-- Version: V002
-- Description: Ensure roles exist and admin user has proper roles assigned

-- Insert roles if they don't exist (using ON CONFLICT to handle duplicates)
INSERT INTO auth_schema.roles (id, name, description, role_type, is_system_role, is_deleted, created_at, updated_at, entity_version) VALUES
('f47ac10b-58cc-4372-a567-0e02b2c3d479', 'SUPER_ADMIN', 'Full platform administration access', 'SYSTEM', true, false, NOW(), NOW(), 1),
('f47ac10b-58cc-4372-a567-0e02b2c3d47a', 'ADMIN', 'Administrative access to manage users and templates', 'ADMIN', true, false, NOW(), NOW(), 1),
('f47ac10b-58cc-4372-a567-0e02b2c3d47b', 'ENTERPRISE_MANAGER', 'Management access to templates and users', 'ENTERPRISE', true, false, NOW(), NOW(), 1),
('f47ac10b-58cc-4372-a567-0e02b2c3d47c', 'ENTERPRISE_USER', 'Basic user access', 'ENTERPRISE', true, false, NOW(), NOW(), 1),
('f47ac10b-58cc-4372-a567-0e02b2c3d47d', 'POLICY_MANAGER', 'Policy management access', 'ADMIN', true, false, NOW(), NOW(), 1)
ON CONFLICT (id) DO UPDATE SET
    name = EXCLUDED.name,
    description = EXCLUDED.description,
    role_type = EXCLUDED.role_type,
    updated_at = NOW();

-- Find admin user and assign ADMIN role (using email to find the user)
INSERT INTO auth_schema.user_roles (user_id, role_id)
SELECT u.id, 'f47ac10b-58cc-4372-a567-0e02b2c3d47a'
FROM auth_schema.users u
WHERE u.email = 'admin@parinaama.com'
  AND NOT EXISTS (
    SELECT 1 FROM auth_schema.user_roles ur
    WHERE ur.user_id = u.id AND ur.role_id = 'f47ac10b-58cc-4372-a567-0e02b2c3d47a'
  );

-- Also assign POLICY_MANAGER role to admin user
INSERT INTO auth_schema.user_roles (user_id, role_id)
SELECT u.id, 'f47ac10b-58cc-4372-a567-0e02b2c3d47d'
FROM auth_schema.users u
WHERE u.email = 'admin@parinaama.com'
  AND NOT EXISTS (
    SELECT 1 FROM auth_schema.user_roles ur
    WHERE ur.user_id = u.id AND ur.role_id = 'f47ac10b-58cc-4372-a567-0e02b2c3d47d'
  );

-- Migration completed: Admin user should now have proper roles assigned