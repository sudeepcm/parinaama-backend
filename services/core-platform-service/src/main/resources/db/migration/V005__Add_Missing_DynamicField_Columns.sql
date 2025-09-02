-- Migration: Add all missing columns to dynamic_fields table
-- Version: V005
-- Description: Add missing JSONB and other columns expected by DynamicField entity

-- Add missing columns to dynamic_fields table
DO $$
BEGIN
    -- Add conditional column if it doesn't exist
    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'dynamic_fields' 
        AND column_name = 'conditional'
    ) THEN
        ALTER TABLE core_schema.dynamic_fields 
        ADD COLUMN conditional JSONB DEFAULT '{}'::jsonb;
        
        RAISE NOTICE 'Added conditional column to dynamic_fields';
    END IF;

    -- Add options column if it doesn't exist
    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'dynamic_fields' 
        AND column_name = 'options'
    ) THEN
        ALTER TABLE core_schema.dynamic_fields 
        ADD COLUMN options JSONB DEFAULT '[]'::jsonb;
        
        RAISE NOTICE 'Added options column to dynamic_fields';
    END IF;

    -- Add default_value column if it doesn't exist
    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'dynamic_fields' 
        AND column_name = 'default_value'
    ) THEN
        ALTER TABLE core_schema.dynamic_fields 
        ADD COLUMN default_value JSONB;
        
        RAISE NOTICE 'Added default_value column to dynamic_fields';
    END IF;

    -- Add config column if it doesn't exist
    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'dynamic_fields' 
        AND column_name = 'config'
    ) THEN
        ALTER TABLE core_schema.dynamic_fields 
        ADD COLUMN config JSONB DEFAULT '{}'::jsonb;
        
        RAISE NOTICE 'Added config column to dynamic_fields';
    END IF;

    -- Add validation column if it doesn't exist
    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'dynamic_fields' 
        AND column_name = 'validation'
    ) THEN
        ALTER TABLE core_schema.dynamic_fields 
        ADD COLUMN validation JSONB DEFAULT '{}'::jsonb;
        
        RAISE NOTICE 'Added validation column to dynamic_fields';
    END IF;

    RAISE NOTICE 'All DynamicField columns verified/added';

END
$$;