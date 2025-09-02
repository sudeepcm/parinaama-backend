-- Create Business Templates Table
-- Version: V016
-- Description: Create business_templates table and related structures

-- ==================== BUSINESS TEMPLATES TABLE ====================

CREATE TABLE IF NOT EXISTS core_schema.business_templates (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    category VARCHAR(50) NOT NULL,
    icon VARCHAR(10),
    is_active BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false,
    display_order INTEGER DEFAULT 0,
    
    -- Template configuration (JSONB)
    metadata JSONB DEFAULT '{}'::jsonb,
    
    -- Localization support (JSONB)
    name_translations JSONB DEFAULT '{}'::jsonb,
    description_translations JSONB DEFAULT '{}'::jsonb,
    
    -- Service and document requirements (JSONB arrays)
    supported_service_types JSONB DEFAULT '[]'::jsonb,
    required_documents JSONB DEFAULT '[]'::jsonb,
    supported_service_templates JSONB DEFAULT '[]'::jsonb,
    
    -- BaseEntity audit fields
    entity_version BIGINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    version BIGINT
);

-- ==================== CUSTOM FIELDS TABLE ====================

CREATE TABLE IF NOT EXISTS core_schema.custom_fields (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    business_template_id UUID NOT NULL,
    field_name VARCHAR(100) NOT NULL,
    display_name VARCHAR(255) NOT NULL,
    field_type VARCHAR(50) NOT NULL,
    is_required BOOLEAN DEFAULT false,
    order_index INTEGER DEFAULT 0,
    group_id VARCHAR(100),
    placeholder TEXT,
    help_text TEXT,
    
    -- Field configuration (JSONB)
    field_configuration JSONB DEFAULT '{}'::jsonb,
    
    -- Validation rules (JSONB)
    validation JSONB DEFAULT '{}'::jsonb,
    
    -- UI configuration (JSONB)
    ui_configuration JSONB DEFAULT '{}'::jsonb,
    
    -- Conditional logic (JSONB)
    conditional_logic JSONB DEFAULT '{}'::jsonb,
    
    -- Localization support (JSONB)
    name_translations JSONB DEFAULT '{}'::jsonb,
    help_text_translations JSONB DEFAULT '{}'::jsonb,
    
    -- BaseEntity audit fields
    entity_version BIGINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    version BIGINT,
    
    -- Foreign key constraint
    CONSTRAINT fk_custom_fields_business_template 
        FOREIGN KEY (business_template_id) 
        REFERENCES core_schema.business_templates(id) 
        ON DELETE CASCADE
);

-- ==================== FIELD OPTIONS TABLE ====================

CREATE TABLE IF NOT EXISTS core_schema.field_options (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    custom_field_id UUID NOT NULL,
    option_value VARCHAR(255) NOT NULL,
    display_text VARCHAR(255) NOT NULL,
    order_index INTEGER DEFAULT 0,
    is_default BOOLEAN DEFAULT false,
    
    -- Option configuration (JSONB)
    option_config JSONB DEFAULT '{}'::jsonb,
    
    -- Localization support (JSONB)
    display_text_translations JSONB DEFAULT '{}'::jsonb,
    
    -- BaseEntity audit fields
    entity_version BIGINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    version BIGINT,
    
    -- Foreign key constraint
    CONSTRAINT fk_field_options_custom_field 
        FOREIGN KEY (custom_field_id) 
        REFERENCES core_schema.custom_fields(id) 
        ON DELETE CASCADE
);

-- ==================== INDEXES ====================

-- Business Templates indexes
CREATE INDEX IF NOT EXISTS idx_business_templates_name ON core_schema.business_templates(name);
CREATE INDEX IF NOT EXISTS idx_business_templates_category ON core_schema.business_templates(category);
CREATE INDEX IF NOT EXISTS idx_business_templates_active ON core_schema.business_templates(is_active);
CREATE INDEX IF NOT EXISTS idx_business_templates_deleted ON core_schema.business_templates(is_deleted);
CREATE INDEX IF NOT EXISTS idx_business_templates_display_order ON core_schema.business_templates(display_order);
CREATE INDEX IF NOT EXISTS idx_business_templates_created_at ON core_schema.business_templates(created_at);

-- Custom Fields indexes
CREATE INDEX IF NOT EXISTS idx_custom_fields_template_id ON core_schema.custom_fields(business_template_id);
CREATE INDEX IF NOT EXISTS idx_custom_fields_name ON core_schema.custom_fields(field_name);
CREATE INDEX IF NOT EXISTS idx_custom_fields_type ON core_schema.custom_fields(field_type);
CREATE INDEX IF NOT EXISTS idx_custom_fields_required ON core_schema.custom_fields(is_required);
CREATE INDEX IF NOT EXISTS idx_custom_fields_order ON core_schema.custom_fields(order_index);

-- Field Options indexes
CREATE INDEX IF NOT EXISTS idx_field_options_custom_field_id ON core_schema.field_options(custom_field_id);
CREATE INDEX IF NOT EXISTS idx_field_options_order ON core_schema.field_options(order_index);

-- ==================== UPDATE TRIGGERS ====================

CREATE TRIGGER update_business_templates_updated_at 
    BEFORE UPDATE ON core_schema.business_templates 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_custom_fields_updated_at 
    BEFORE UPDATE ON core_schema.custom_fields 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_field_options_updated_at 
    BEFORE UPDATE ON core_schema.field_options 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- ==================== SAMPLE DATA ====================

-- Insert Sample Business Templates
INSERT INTO core_schema.business_templates (id, name, description, category, icon, is_active, display_order, supported_service_types, required_documents) VALUES 
(gen_random_uuid(), 'Restaurant & Food Service', 'Complete template for restaurants, cafes, and food delivery services', 'FOOD_AND_BEVERAGE', '🍽️', true, 1, 
 '["DINE_IN", "TAKEAWAY", "DELIVERY", "CATERING"]'::jsonb, 
 '["FOOD_LICENSE", "GST_CERTIFICATE", "FIRE_SAFETY"]'::jsonb),

(gen_random_uuid(), 'Home Services Business', 'Template for cleaning, maintenance, and repair services', 'HOME_SERVICES', '🏠', true, 2, 
 '["CLEANING", "MAINTENANCE", "REPAIRS", "GARDENING"]'::jsonb, 
 '["IDENTITY_PROOF", "ADDRESS_PROOF", "SKILL_CERTIFICATE"]'::jsonb),

(gen_random_uuid(), 'Beauty & Wellness Center', 'Template for salons, spas, and wellness centers', 'BEAUTY_WELLNESS', '💄', true, 3, 
 '["HAIR_CARE", "SKIN_CARE", "MASSAGE", "FITNESS"]'::jsonb, 
 '["COSMETOLOGY_LICENSE", "HEALTH_CERTIFICATE", "GST_CERTIFICATE"]'::jsonb);

-- Insert Sample Custom Fields for Restaurant Template
INSERT INTO core_schema.custom_fields (id, business_template_id, field_name, display_name, field_type, is_required, order_index, placeholder, help_text) 
SELECT 
    gen_random_uuid(), 
    bt.id, 
    'restaurant_type', 
    'Restaurant Type', 
    'SELECT', 
    true, 
    1, 
    'Select type of restaurant', 
    'Choose the primary type of restaurant business'
FROM core_schema.business_templates bt WHERE bt.name = 'Restaurant & Food Service';

INSERT INTO core_schema.custom_fields (id, business_template_id, field_name, display_name, field_type, is_required, order_index, placeholder, help_text) 
SELECT 
    gen_random_uuid(), 
    bt.id, 
    'cuisine_types', 
    'Cuisine Types', 
    'MULTI_SELECT', 
    true, 
    2, 
    'Select cuisines offered', 
    'Multiple cuisines can be selected'
FROM core_schema.business_templates bt WHERE bt.name = 'Restaurant & Food Service';

INSERT INTO core_schema.custom_fields (id, business_template_id, field_name, display_name, field_type, is_required, order_index, placeholder, help_text) 
SELECT 
    gen_random_uuid(), 
    bt.id, 
    'seating_capacity', 
    'Seating Capacity', 
    'NUMBER', 
    false, 
    3, 
    'Enter total seating capacity', 
    'Total number of customers that can be seated at once'
FROM core_schema.business_templates bt WHERE bt.name = 'Restaurant & Food Service';

-- Insert Field Options for Restaurant Type
INSERT INTO core_schema.field_options (id, custom_field_id, option_value, display_text, order_index, is_default) 
SELECT 
    gen_random_uuid(), 
    cf.id, 
    'fast_food', 
    'Fast Food', 
    1, 
    false
FROM core_schema.custom_fields cf 
INNER JOIN core_schema.business_templates bt ON cf.business_template_id = bt.id 
WHERE bt.name = 'Restaurant & Food Service' AND cf.field_name = 'restaurant_type';

INSERT INTO core_schema.field_options (id, custom_field_id, option_value, display_text, order_index, is_default) 
SELECT 
    gen_random_uuid(), 
    cf.id, 
    'casual_dining', 
    'Casual Dining', 
    2, 
    true
FROM core_schema.custom_fields cf 
INNER JOIN core_schema.business_templates bt ON cf.business_template_id = bt.id 
WHERE bt.name = 'Restaurant & Food Service' AND cf.field_name = 'restaurant_type';

INSERT INTO core_schema.field_options (id, custom_field_id, option_value, display_text, order_index, is_default) 
SELECT 
    gen_random_uuid(), 
    cf.id, 
    'fine_dining', 
    'Fine Dining', 
    3, 
    false
FROM core_schema.custom_fields cf 
INNER JOIN core_schema.business_templates bt ON cf.business_template_id = bt.id 
WHERE bt.name = 'Restaurant & Food Service' AND cf.field_name = 'restaurant_type';

-- Grant permissions
GRANT SELECT, INSERT, UPDATE, DELETE ON core_schema.business_templates TO parinaama_user;
GRANT SELECT, INSERT, UPDATE, DELETE ON core_schema.custom_fields TO parinaama_user;
GRANT SELECT, INSERT, UPDATE, DELETE ON core_schema.field_options TO parinaama_user;
GRANT USAGE ON ALL SEQUENCES IN SCHEMA core_schema TO parinaama_user;