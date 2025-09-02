-- Create business_categories table and related tables for configurable business categories
-- This provides dropdown options for business template categories

CREATE TABLE IF NOT EXISTS core_schema.business_categories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(500),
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
    entity_version BIGINT DEFAULT 0
);

-- Create table for business category name translations
CREATE TABLE IF NOT EXISTS core_schema.business_category_translations (
    business_category_id UUID NOT NULL,
    language_code VARCHAR(255) NOT NULL,
    translated_name VARCHAR(255),
    PRIMARY KEY (business_category_id, language_code),
    FOREIGN KEY (business_category_id) REFERENCES core_schema.business_categories(id) ON DELETE CASCADE
);

-- Create table for business category description translations  
CREATE TABLE IF NOT EXISTS core_schema.business_category_description_translations (
    business_category_id UUID NOT NULL,
    language_code VARCHAR(255) NOT NULL,
    translated_description VARCHAR(1000),
    PRIMARY KEY (business_category_id, language_code),
    FOREIGN KEY (business_category_id) REFERENCES core_schema.business_categories(id) ON DELETE CASCADE
);

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_business_categories_code ON core_schema.business_categories(code);
CREATE INDEX IF NOT EXISTS idx_business_categories_active ON core_schema.business_categories(is_active, is_deleted);
CREATE INDEX IF NOT EXISTS idx_business_categories_display_order ON core_schema.business_categories(display_order);
CREATE INDEX IF NOT EXISTS idx_business_category_translations_lang ON core_schema.business_category_translations(language_code);
CREATE INDEX IF NOT EXISTS idx_business_category_desc_translations_lang ON core_schema.business_category_description_translations(language_code);

-- Add comments
COMMENT ON TABLE core_schema.business_categories IS 'Configurable business categories for business templates';
COMMENT ON COLUMN core_schema.business_categories.code IS 'Unique code for the business category (used for API references)';
COMMENT ON COLUMN core_schema.business_categories.icon IS 'Material Design icon name for UI display';
COMMENT ON COLUMN core_schema.business_categories.color IS 'Hex color code for category visualization';
COMMENT ON COLUMN core_schema.business_categories.display_order IS 'Sort order for displaying categories in dropdowns';