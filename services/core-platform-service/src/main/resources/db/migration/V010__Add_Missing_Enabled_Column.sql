-- Migration: Add missing enabled column to policies table
-- Version: V010
-- Description: Add missing enabled column expected by Policy entity

-- Add enabled column to policies table
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'policies' 
        AND column_name = 'enabled'
    ) THEN
        ALTER TABLE core_schema.policies 
        ADD COLUMN enabled BOOLEAN DEFAULT true;
        
        RAISE NOTICE 'Added enabled column to policies';
    END IF;

    RAISE NOTICE 'Enabled column verification complete';

END
$$;