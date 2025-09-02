-- Create document_required table if it doesn't exist
-- Version: V013
-- Description: Ensure document_required table exists with proper schema

-- Create the document_required table
CREATE TABLE IF NOT EXISTS core_schema.document_required (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    document_type VARCHAR(50) NOT NULL,
    required BOOLEAN DEFAULT FALSE,
    category VARCHAR(50) DEFAULT 'CUSTOMER',
    
    -- JSONB columns for complex data
    file_validation JSONB DEFAULT '{}'::jsonb,
    verification JSONB DEFAULT '{}'::jsonb,
    usage_rules JSONB DEFAULT '{}'::jsonb,
    compliance JSONB DEFAULT '{}'::jsonb,
    display JSONB DEFAULT '{}'::jsonb,
    
    -- Audit fields
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_deleted BOOLEAN DEFAULT FALSE,
    created_by VARCHAR(255),
    updated_by VARCHAR(255)
);

-- Create indexes for document_required table
CREATE INDEX IF NOT EXISTS idx_document_required_type ON core_schema.document_required(document_type);
CREATE INDEX IF NOT EXISTS idx_document_required_category ON core_schema.document_required(category);
CREATE INDEX IF NOT EXISTS idx_document_required_required ON core_schema.document_required(required);
CREATE INDEX IF NOT EXISTS idx_document_required_created_at ON core_schema.document_required(created_at);
CREATE INDEX IF NOT EXISTS idx_document_required_is_deleted ON core_schema.document_required(is_deleted);

-- Insert sample document requirements if table is empty
INSERT INTO core_schema.document_required (name, description, document_type, required, category, file_validation) 
SELECT 
    'Government ID Proof' as name,
    'Valid government-issued identity document' as description,
    'IDENTITY' as document_type,
    true as required,
    'CUSTOMER' as category,
    '{"allowedTypes": ["pdf", "jpg", "jpeg", "png"], "maxSize": 5, "requireBothSides": true}' as file_validation
WHERE NOT EXISTS (SELECT 1 FROM core_schema.document_required WHERE name = 'Government ID Proof');

INSERT INTO core_schema.document_required (name, description, document_type, required, category, file_validation) 
SELECT 
    'Address Proof' as name,
    'Document showing current residential address' as description,
    'ADDRESS' as document_type,
    false as required,
    'CUSTOMER' as category,
    '{"allowedTypes": ["pdf", "jpg", "jpeg", "png"], "maxSize": 5, "requireBothSides": false}' as file_validation
WHERE NOT EXISTS (SELECT 1 FROM core_schema.document_required WHERE name = 'Address Proof');

-- Add updated_at trigger
CREATE TRIGGER update_document_required_updated_at 
    BEFORE UPDATE ON core_schema.document_required 
    FOR EACH ROW 
    EXECUTE FUNCTION update_updated_at_column();