-- Add entity_version column to all tables for BaseEntity optimistic locking
-- This resolves the column name conflict between BaseEntity.version and Policy.templateVersion

-- Add entity_version column to all core_schema tables
ALTER TABLE core_schema.service_templates ADD COLUMN IF NOT EXISTS entity_version BIGINT DEFAULT 0;
ALTER TABLE core_schema.dynamic_fields ADD COLUMN IF NOT EXISTS entity_version BIGINT DEFAULT 0;
ALTER TABLE core_schema.booking_units ADD COLUMN IF NOT EXISTS entity_version BIGINT DEFAULT 0;
ALTER TABLE core_schema.policies ADD COLUMN IF NOT EXISTS entity_version BIGINT DEFAULT 0;
ALTER TABLE core_schema.document_required ADD COLUMN IF NOT EXISTS entity_version BIGINT DEFAULT 0;
ALTER TABLE core_schema.consent_letter_templates ADD COLUMN IF NOT EXISTS entity_version BIGINT DEFAULT 0;

-- Update existing records to have entity_version = 0
UPDATE core_schema.service_templates SET entity_version = 0 WHERE entity_version IS NULL;
UPDATE core_schema.dynamic_fields SET entity_version = 0 WHERE entity_version IS NULL;
UPDATE core_schema.booking_units SET entity_version = 0 WHERE entity_version IS NULL;
UPDATE core_schema.policies SET entity_version = 0 WHERE entity_version IS NULL;
UPDATE core_schema.document_required SET entity_version = 0 WHERE entity_version IS NULL;
UPDATE core_schema.consent_letter_templates SET entity_version = 0 WHERE entity_version IS NULL;

-- Make entity_version NOT NULL
ALTER TABLE core_schema.service_templates ALTER COLUMN entity_version SET NOT NULL;
ALTER TABLE core_schema.dynamic_fields ALTER COLUMN entity_version SET NOT NULL;
ALTER TABLE core_schema.booking_units ALTER COLUMN entity_version SET NOT NULL;
ALTER TABLE core_schema.policies ALTER COLUMN entity_version SET NOT NULL;
ALTER TABLE core_schema.document_required ALTER COLUMN entity_version SET NOT NULL;
ALTER TABLE core_schema.consent_letter_templates ALTER COLUMN entity_version SET NOT NULL;