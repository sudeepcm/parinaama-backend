-- Add missing version column to document_required table
-- Version: V014
-- Description: Add the version column that is expected by BaseEntity

-- Add version column to document_required table
ALTER TABLE core_schema.document_required 
ADD COLUMN IF NOT EXISTS version BIGINT DEFAULT 0;

-- Update existing records to have version 0
UPDATE core_schema.document_required 
SET version = 0 
WHERE version IS NULL;