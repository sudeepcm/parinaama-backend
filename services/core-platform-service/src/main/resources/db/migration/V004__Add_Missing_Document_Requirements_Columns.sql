-- Migration: Add all missing columns to document_requirements table
-- Version: V004
-- Description: Add missing JSONB columns that are expected by DocumentRequired entity

-- Add missing columns to document_requirements table
DO $$
BEGIN
    -- Add display column if it doesn't exist
    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'document_requirements' 
        AND column_name = 'display'
    ) THEN
        ALTER TABLE core_schema.document_requirements 
        ADD COLUMN display JSONB DEFAULT '{}'::jsonb;
        
        RAISE NOTICE 'Added display column to document_requirements';
    END IF;

    -- Add usage_rules column if it doesn't exist
    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'document_requirements' 
        AND column_name = 'usage_rules'
    ) THEN
        ALTER TABLE core_schema.document_requirements 
        ADD COLUMN usage_rules JSONB DEFAULT '{}'::jsonb;
        
        RAISE NOTICE 'Added usage_rules column to document_requirements';
    END IF;

    -- Add compliance column if it doesn't exist  
    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'document_requirements' 
        AND column_name = 'compliance'
    ) THEN
        ALTER TABLE core_schema.document_requirements 
        ADD COLUMN compliance JSONB DEFAULT '{}'::jsonb;
        
        RAISE NOTICE 'Added compliance column to document_requirements';
    END IF;

    -- Verify all expected columns exist
    RAISE NOTICE 'Verifying document_requirements table structure...';
    
    -- Check for file_validation column
    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'document_requirements' 
        AND column_name = 'file_validation'
    ) THEN
        ALTER TABLE core_schema.document_requirements 
        ADD COLUMN file_validation JSONB DEFAULT '{}'::jsonb;
        
        RAISE NOTICE 'Added file_validation column to document_requirements';
    END IF;

    -- Check for verification column
    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'document_requirements' 
        AND column_name = 'verification'
    ) THEN
        ALTER TABLE core_schema.document_requirements 
        ADD COLUMN verification JSONB DEFAULT '{}'::jsonb;
        
        RAISE NOTICE 'Added verification column to document_requirements';
    END IF;

END
$$;