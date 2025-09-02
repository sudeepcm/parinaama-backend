-- Service Template System Database Migration
-- Version: V002
-- Description: Create all Service Template tables with sample data

-- ==================== SERVICE TEMPLATES TABLE ====================

CREATE TABLE IF NOT EXISTS core_schema.service_templates (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    description TEXT,
    version VARCHAR(20) DEFAULT '1.0.0',
    status VARCHAR(20) DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'ACTIVE', 'INACTIVE', 'ARCHIVED')),
    
    -- Component Configuration (JSONB)
    field_configuration JSONB DEFAULT '[]'::jsonb,
    
    -- Component References
    cancellation_policy_id VARCHAR(255),
    fulfillment_policy_id VARCHAR(255),
    consent_letter_template_id VARCHAR(255),
    
    -- Service Properties (JSONB)
    service_properties JSONB DEFAULT '[]'::jsonb,
    
    -- Template Configuration (JSONB)
    configuration JSONB DEFAULT '{}'::jsonb,
    
    -- Analytics (JSONB)
    analytics JSONB DEFAULT '{}'::jsonb,
    
    -- Metadata (JSONB)
    metadata JSONB DEFAULT '{}'::jsonb,
    
    -- Validation Rules (JSONB)
    validation_rules JSONB DEFAULT '{}'::jsonb,
    
    -- Audit fields
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_deleted BOOLEAN DEFAULT FALSE
);

-- Service Template Booking Units Junction Table
CREATE TABLE IF NOT EXISTS core_schema.service_template_booking_units (
    service_template_id UUID REFERENCES core_schema.service_templates(id) ON DELETE CASCADE,
    booking_unit_id VARCHAR(255) NOT NULL,
    PRIMARY KEY (service_template_id, booking_unit_id)
);

-- Service Template Document Requirements Junction Table
CREATE TABLE IF NOT EXISTS core_schema.service_template_document_requirements (
    service_template_id UUID REFERENCES core_schema.service_templates(id) ON DELETE CASCADE,
    document_required_id VARCHAR(255) NOT NULL,
    PRIMARY KEY (service_template_id, document_required_id)
);

-- ==================== SERVICE PROPERTIES TABLE ====================

CREATE TABLE IF NOT EXISTS core_schema.service_properties (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) UNIQUE NOT NULL,
    label VARCHAR(255) NOT NULL,
    property_type VARCHAR(50) NOT NULL,
    description TEXT,
    required BOOLEAN DEFAULT FALSE,
    order_index INTEGER DEFAULT 0,
    category VARCHAR(50) DEFAULT 'CORE',
    status VARCHAR(20) DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE', 'DEPRECATED')),
    
    -- Default value (JSONB)
    default_value JSONB,
    
    -- Type-specific configuration (JSONB)
    type_config JSONB DEFAULT '{}'::jsonb,
    
    -- Validation rules (JSONB)
    validation_rules JSONB DEFAULT '{}'::jsonb,
    
    -- UI configuration (JSONB)
    ui_config JSONB DEFAULT '{}'::jsonb,
    
    -- Metadata (JSONB)
    metadata JSONB DEFAULT '{}'::jsonb,
    
    -- Conditional logic (JSONB)
    conditional_logic JSONB DEFAULT '{}'::jsonb,
    
    -- Audit fields
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_deleted BOOLEAN DEFAULT FALSE
);

-- ==================== DYNAMIC FIELDS TABLE ====================

CREATE TABLE IF NOT EXISTS core_schema.dynamic_fields (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) UNIQUE NOT NULL,
    label VARCHAR(255) NOT NULL,
    field_type VARCHAR(50) NOT NULL,
    required BOOLEAN DEFAULT FALSE,
    placeholder TEXT,
    description TEXT,
    order_index INTEGER DEFAULT 0,
    group_id VARCHAR(100),
    
    -- Field configuration (JSONB)
    field_configuration JSONB DEFAULT '{}'::jsonb,
    
    -- Validation rules (JSONB)
    validation JSONB DEFAULT '{}'::jsonb,
    
    -- UI configuration (JSONB)
    ui_configuration JSONB DEFAULT '{}'::jsonb,
    
    -- Conditional logic (JSONB)
    conditional_logic JSONB DEFAULT '{}'::jsonb,
    
    -- Analytics (JSONB)
    analytics JSONB DEFAULT '{}'::jsonb,
    
    -- Metadata (JSONB)
    metadata JSONB DEFAULT '{}'::jsonb,
    
    -- Audit fields
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_deleted BOOLEAN DEFAULT FALSE
);

-- ==================== BOOKING UNITS TABLE ====================

CREATE TABLE IF NOT EXISTS core_schema.booking_units (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    description TEXT,
    unit_type VARCHAR(50) NOT NULL,
    status VARCHAR(20) DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE')),
    
    -- Pricing configuration (JSONB)
    pricing_configuration JSONB DEFAULT '{}'::jsonb,
    
    -- Display configuration (JSONB)
    display_configuration JSONB DEFAULT '{}'::jsonb,
    
    -- Analytics (JSONB)
    analytics JSONB DEFAULT '{}'::jsonb,
    
    -- Metadata (JSONB)
    metadata JSONB DEFAULT '{}'::jsonb,
    
    -- Audit fields
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_deleted BOOLEAN DEFAULT FALSE
);

-- ==================== POLICIES TABLE ====================

CREATE TABLE IF NOT EXISTS core_schema.policies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    description TEXT,
    policy_type VARCHAR(50) NOT NULL,
    status VARCHAR(20) DEFAULT 'ACTIVE' CHECK (status IN ('DRAFT', 'ACTIVE', 'INACTIVE', 'ARCHIVED')),
    version VARCHAR(20) DEFAULT '1.0.0',
    
    -- Policy configuration (JSONB)
    cancellation_policy JSONB DEFAULT '{}'::jsonb,
    fulfillment_policy JSONB DEFAULT '{}'::jsonb,
    privacy_policy JSONB DEFAULT '{}'::jsonb,
    terms_policy JSONB DEFAULT '{}'::jsonb,
    
    -- Legal compliance (JSONB)
    legal_compliance JSONB DEFAULT '{}'::jsonb,
    
    -- Analytics (JSONB)
    analytics JSONB DEFAULT '{}'::jsonb,
    
    -- Metadata (JSONB)
    metadata JSONB DEFAULT '{}'::jsonb,
    
    -- Audit fields
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_deleted BOOLEAN DEFAULT FALSE
);

-- ==================== DOCUMENT REQUIRED TABLE ====================

CREATE TABLE IF NOT EXISTS core_schema.document_required (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    description TEXT,
    document_type VARCHAR(50) NOT NULL,
    required BOOLEAN DEFAULT FALSE,
    category VARCHAR(50) DEFAULT 'CUSTOMER',
    
    -- File validation (JSONB)
    file_validation JSONB DEFAULT '{}'::jsonb,
    
    -- Processing configuration (JSONB)
    processing JSONB DEFAULT '{}'::jsonb,
    
    -- Verification configuration (JSONB)
    verification JSONB DEFAULT '{}'::jsonb,
    
    -- Analytics (JSONB)
    analytics JSONB DEFAULT '{}'::jsonb,
    
    -- Metadata (JSONB)
    metadata JSONB DEFAULT '{}'::jsonb,
    
    -- Audit fields
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_deleted BOOLEAN DEFAULT FALSE
);

-- ==================== CONSENT LETTER TEMPLATES TABLE ====================

CREATE TABLE IF NOT EXISTS core_schema.consent_letter_templates (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    description TEXT,
    template_type VARCHAR(50) NOT NULL,
    language VARCHAR(10) DEFAULT 'en',
    version VARCHAR(20) DEFAULT '1.0.0',
    status VARCHAR(20) DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'ACTIVE', 'INACTIVE', 'ARCHIVED', 'PENDING_APPROVAL')),
    
    -- Template content (JSONB)
    content JSONB DEFAULT '{}'::jsonb,
    
    -- Legal compliance (JSONB)
    legal_compliance JSONB DEFAULT '{}'::jsonb,
    
    -- Variable configuration (JSONB)
    variable_configuration JSONB DEFAULT '{}'::jsonb,
    
    -- OTP approval configuration (JSONB)
    otp_approval_config JSONB DEFAULT '{}'::jsonb,
    
    -- Multi-language support (JSONB)
    translations JSONB DEFAULT '{}'::jsonb,
    
    -- Usage analytics (JSONB)
    usage_analytics JSONB DEFAULT '{}'::jsonb,
    
    -- Metadata (JSONB)
    metadata JSONB DEFAULT '{}'::jsonb,
    
    -- Audit fields
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_deleted BOOLEAN DEFAULT FALSE
);

-- ==================== INDEXES ====================

-- Service Templates indexes
CREATE INDEX IF NOT EXISTS idx_service_templates_name ON core_schema.service_templates(name);
CREATE INDEX IF NOT EXISTS idx_service_templates_status ON core_schema.service_templates(status);
CREATE INDEX IF NOT EXISTS idx_service_templates_created_at ON core_schema.service_templates(created_at);

-- Service Properties indexes
CREATE INDEX IF NOT EXISTS idx_service_properties_name ON core_schema.service_properties(name);
CREATE INDEX IF NOT EXISTS idx_service_properties_type ON core_schema.service_properties(property_type);
CREATE INDEX IF NOT EXISTS idx_service_properties_category ON core_schema.service_properties(category);

-- Dynamic Fields indexes
CREATE INDEX IF NOT EXISTS idx_dynamic_fields_name ON core_schema.dynamic_fields(name);
CREATE INDEX IF NOT EXISTS idx_dynamic_fields_type ON core_schema.dynamic_fields(field_type);
CREATE INDEX IF NOT EXISTS idx_dynamic_fields_group ON core_schema.dynamic_fields(group_id);

-- Booking Units indexes
CREATE INDEX IF NOT EXISTS idx_booking_units_type ON core_schema.booking_units(unit_type);
CREATE INDEX IF NOT EXISTS idx_booking_units_status ON core_schema.booking_units(status);

-- Policies indexes
CREATE INDEX IF NOT EXISTS idx_policies_type ON core_schema.policies(policy_type);
CREATE INDEX IF NOT EXISTS idx_policies_status ON core_schema.policies(status);

-- Document Required indexes
CREATE INDEX IF NOT EXISTS idx_document_required_type ON core_schema.document_required(document_type);
CREATE INDEX IF NOT EXISTS idx_document_required_category ON core_schema.document_required(category);

-- Consent Letter Templates indexes
CREATE INDEX IF NOT EXISTS idx_consent_templates_type ON core_schema.consent_letter_templates(template_type);
CREATE INDEX IF NOT EXISTS idx_consent_templates_language ON core_schema.consent_letter_templates(language);
CREATE INDEX IF NOT EXISTS idx_consent_templates_status ON core_schema.consent_letter_templates(status);

-- ==================== SAMPLE DATA ====================

-- Insert Sample Service Properties (matching AdminUI mock data)
INSERT INTO core_schema.service_properties (id, name, label, property_type, description, required, category, default_value, type_config, metadata) VALUES 
(gen_random_uuid(), 'serviceName', 'Service Name', 'TEXT', 'The display name for this specific service', true, 'CORE', '""', 
 '{"placeholder": "e.g., Premium Home Cleaning", "maxLength": 100}', 
 '{"category": "core", "tags": ["basic", "essential"], "usageCount": 15}'),

(gen_random_uuid(), 'serviceImages', 'Service Images', 'IMAGE_ARRAY', 'Photos showcasing the service quality and results', false, 'CORE', '[]', 
 '{"maxFiles": 5, "allowedFormats": ["jpg", "jpeg", "png", "webp"], "maxSizeKB": 2048}', 
 '{"category": "core", "tags": ["visual", "marketing"], "usageCount": 12}'),

(gen_random_uuid(), 'serviceDuration', 'Service Duration', 'NUMBER', 'Expected time to complete the service (in hours)', true, 'CORE', '1', 
 '{"min": 0.5, "max": 24, "step": 0.5, "unit": "hours"}', 
 '{"category": "core", "tags": ["time", "planning"], "usageCount": 18}'),

(gen_random_uuid(), 'basePrice', 'Base Price', 'CURRENCY', 'Starting price for this service', true, 'PRICING', '0', 
 '{"min": 0, "max": 50000, "unit": "₹"}', 
 '{"category": "pricing", "tags": ["cost", "pricing"], "usageCount": 20}'),

(gen_random_uuid(), 'availableDays', 'Available Days', 'MULTI_SELECT', 'Days of the week when this service is available', true, 'PRICING', '["monday", "tuesday", "wednesday", "thursday", "friday", "saturday"]', 
 '{"options": [{"value": "monday", "label": "Monday"}, {"value": "tuesday", "label": "Tuesday"}, {"value": "wednesday", "label": "Wednesday"}, {"value": "thursday", "label": "Thursday"}, {"value": "friday", "label": "Friday"}, {"value": "saturday", "label": "Saturday"}, {"value": "sunday", "label": "Sunday"}]}', 
 '{"category": "pricing", "tags": ["availability", "schedule"], "usageCount": 14}');

-- Insert Sample Dynamic Fields (matching AdminUI mock data)
INSERT INTO core_schema.dynamic_fields (id, name, label, field_type, required, placeholder, description, order_index, group_id) VALUES 
(gen_random_uuid(), 'customer_name', 'Customer Name', 'TEXT', true, 'Enter your full name', 'Legal name as per identity document', 1, 'customer_info'),
(gen_random_uuid(), 'customer_phone', 'Phone Number', 'PHONE', true, 'Enter 10-digit mobile number', 'Primary contact number for service communication', 2, 'customer_info'),
(gen_random_uuid(), 'service_address', 'Service Address', 'ADDRESS', true, 'Enter complete address where service is needed', 'Exact location where service will be provided', 3, 'service_details'),
(gen_random_uuid(), 'preferred_date', 'Preferred Service Date', 'DATE', true, 'Select your preferred date', 'When would you like the service to be completed', 4, 'service_details'),
(gen_random_uuid(), 'special_instructions', 'Special Instructions', 'TEXTAREA', false, 'Any specific requirements or instructions', 'Additional details that might help our service provider', 5, 'service_details');

-- Insert Sample Booking Units (matching AdminUI mock data)
INSERT INTO core_schema.booking_units (id, name, description, unit_type, status) VALUES 
(gen_random_uuid(), 'Per Room', 'Charged per room', 'PER_ROOM', 'ACTIVE'),
(gen_random_uuid(), 'Per Person', 'Charged per person', 'PER_PERSON', 'ACTIVE'),
(gen_random_uuid(), 'Per Hour', 'Charged per hour', 'PER_HOUR', 'ACTIVE'),
(gen_random_uuid(), 'Per Day', 'Charged per day', 'PER_DAY', 'ACTIVE'),
(gen_random_uuid(), 'Per Square Meter', 'Charged per square meter', 'PER_SQUARE_METER', 'ACTIVE'),
(gen_random_uuid(), 'Per Vehicle', 'Charged per vehicle', 'PER_VEHICLE', 'ACTIVE'),
(gen_random_uuid(), 'Per Package', 'Charged per package', 'PER_PACKAGE', 'ACTIVE'),
(gen_random_uuid(), 'Per Item', 'Charged per item', 'PER_ITEM', 'ACTIVE');

-- Insert Sample Policies (matching AdminUI mock data)
INSERT INTO core_schema.policies (id, name, description, policy_type, status, cancellation_policy, fulfillment_policy) VALUES 
(gen_random_uuid(), 'Standard Cancellation Policy', 'Default cancellation policy for home services', 'CANCELLATION', 'ACTIVE', 
 '{"rules": [{"id": "rule_001", "timeBeforeService": 24, "timeUnit": "hours", "refundPercentage": 100, "cancellationFee": 0, "description": "Full refund if cancelled 24+ hours before"}, {"id": "rule_002", "timeBeforeService": 2, "timeUnit": "hours", "refundPercentage": 50, "cancellationFee": 0, "description": "50% refund if cancelled 2-24 hours before"}], "noShowPolicy": {"enabled": true, "refundPercentage": 0, "rescheduleAllowed": true, "penaltyAmount": 0}}', '{}'),

(gen_random_uuid(), 'Standard Fulfillment Policy', 'Service completion and quality assurance policy', 'FULFILLMENT', 'ACTIVE', '{}', 
 '{"completionCriteria": {"requiresPhotoProof": true, "requiresCustomerConfirmation": true, "requiresQualityRating": true, "minimumRating": 3, "autoCompleteAfter": 24}, "paymentRelease": {"releaseCondition": "service_completion", "holdPeriod": 24, "disputeWindow": 72}}');

-- Insert Sample Document Requirements (matching AdminUI mock data)
INSERT INTO core_schema.document_required (id, name, description, document_type, required, category, file_validation) VALUES 
(gen_random_uuid(), 'Government ID Proof', 'Valid government-issued identity document', 'IDENTITY', true, 'CUSTOMER', 
 '{"allowedTypes": ["pdf", "jpg", "jpeg", "png"], "maxSize": 5, "requireBothSides": true}'),

(gen_random_uuid(), 'Address Proof', 'Document showing current residential address', 'ADDRESS', false, 'CUSTOMER', 
 '{"allowedTypes": ["pdf", "jpg", "jpeg", "png"], "maxSize": 5, "requireBothSides": false}');

-- Insert Sample Consent Letter Templates (matching AdminUI mock data)
INSERT INTO core_schema.consent_letter_templates (id, name, description, template_type, language, version, status, content) VALUES 
(gen_random_uuid(), 'Home Service Agreement', 'Standard agreement for home cleaning services', 'SERVICE_AGREEMENT', 'en', '1.0.0', 'ACTIVE', 
 '{"title": "Home Service Agreement", "body": "This agreement is between {{customer_name}} and {{enterprise_name}} for {{service_name}} service.\n\nService Details:\n- Service: {{service_name}}\n- Date: {{service_date}}\n- Amount: {{service_amount}}\n- Location: {{service_address}}\n\nTerms and Conditions:\n1. The service will be provided as per the agreed specifications\n2. Payment terms as per the booking confirmation\n3. Cancellation policy as per platform guidelines\n4. Both parties agree to the terms mentioned above\n\nCustomer Signature: _________________\nDate: {{current_date}}\n\nService Provider Signature: _________________\nDate: {{current_date}}", "variables": ["customer_name", "enterprise_name", "service_name", "service_date", "service_amount", "service_address"]}');

-- Insert Sample Service Template (matching AdminUI mock data)
INSERT INTO core_schema.service_templates (id, name, description, version, status, analytics, configuration) VALUES 
(gen_random_uuid(), 'Home Cleaning Service', 'Complete home cleaning service template', '1.0.0', 'ACTIVE', 
 '{"totalBookings": 150, "activeEnterprises": 25, "averageRating": 4.2, "popularityScore": 85}',
 '{"serviceType": "on_demand", "customerTypes": ["individual"], "payment": {"paymentTiming": "on_booking", "advancePaymentPercentage": 30}}');

-- Update timestamp triggers
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_service_templates_updated_at BEFORE UPDATE ON core_schema.service_templates FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_service_properties_updated_at BEFORE UPDATE ON core_schema.service_properties FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_dynamic_fields_updated_at BEFORE UPDATE ON core_schema.dynamic_fields FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_booking_units_updated_at BEFORE UPDATE ON core_schema.booking_units FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_policies_updated_at BEFORE UPDATE ON core_schema.policies FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_document_required_updated_at BEFORE UPDATE ON core_schema.document_required FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_consent_letter_templates_updated_at BEFORE UPDATE ON core_schema.consent_letter_templates FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Grant permissions
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA core_schema TO parinaama_user;
GRANT USAGE ON ALL SEQUENCES IN SCHEMA core_schema TO parinaama_user;