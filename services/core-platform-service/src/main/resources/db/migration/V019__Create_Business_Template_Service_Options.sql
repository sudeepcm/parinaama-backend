-- Create business_template_service_options table
-- This provides simple service options that can be selected when creating business templates
-- Different from the complex service_templates table which is for full service configuration

CREATE TABLE IF NOT EXISTS core_schema.business_template_service_options (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    category_code VARCHAR(50) NOT NULL,
    icon VARCHAR(20),
    color VARCHAR(20),
    is_active BOOLEAN NOT NULL DEFAULT true,
    is_deleted BOOLEAN NOT NULL DEFAULT false,
    display_order INTEGER NOT NULL DEFAULT 0,
    
    -- BaseEntity columns
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    entity_version BIGINT DEFAULT 0,
    
    -- Foreign key reference to business categories
    FOREIGN KEY (category_code) REFERENCES core_schema.business_categories(code) ON DELETE CASCADE
);

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_bt_service_options_code ON core_schema.business_template_service_options(code);
CREATE INDEX IF NOT EXISTS idx_bt_service_options_category ON core_schema.business_template_service_options(category_code);
CREATE INDEX IF NOT EXISTS idx_bt_service_options_active ON core_schema.business_template_service_options(is_active, is_deleted);
CREATE INDEX IF NOT EXISTS idx_bt_service_options_display_order ON core_schema.business_template_service_options(display_order);

-- Add comments
COMMENT ON TABLE core_schema.business_template_service_options IS 'Simple service template options for business template selection';
COMMENT ON COLUMN core_schema.business_template_service_options.code IS 'Unique code for the service template option';
COMMENT ON COLUMN core_schema.business_template_service_options.category_code IS 'References business_categories.code for grouping';
COMMENT ON COLUMN core_schema.business_template_service_options.icon IS 'Material Design icon name for UI display';
COMMENT ON COLUMN core_schema.business_template_service_options.color IS 'Hex color code for service template visualization';
COMMENT ON COLUMN core_schema.business_template_service_options.display_order IS 'Sort order for displaying service templates in UI';