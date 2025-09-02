-- Migration: Add display_order column to dynamic_fields table
-- Version: V006
-- Description: Add missing display_order column expected by DynamicField entity

-- Add display_order column to dynamic_fields table
DO $$
BEGIN
    -- Add display_order column if it doesn't exist
    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'dynamic_fields' 
        AND column_name = 'display_order'
    ) THEN
        ALTER TABLE core_schema.dynamic_fields 
        ADD COLUMN display_order INTEGER DEFAULT 0;
        
        RAISE NOTICE 'Added display_order column to dynamic_fields';
    END IF;

    RAISE NOTICE 'Display order column verification complete';

END
$$;