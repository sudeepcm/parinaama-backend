-- Migration: Add missing BaseEntity columns to all schemas
-- Version: V012
-- Description: Add is_deleted and other BaseEntity columns to tables in all schemas

-- Add missing BaseEntity columns across all schemas
DO $$
DECLARE
    rec record;
    target_schema text;
    target_table text;
BEGIN
    -- Loop through all tables in auth_schema, core_schema, and files_schema
    FOR rec IN 
        SELECT schemaname, tablename 
        FROM pg_tables 
        WHERE schemaname IN ('auth_schema', 'core_schema', 'files_schema')
        AND tablename != 'flyway_schema_history'
        ORDER BY schemaname, tablename
    LOOP
        target_schema := rec.schemaname;
        target_table := rec.tablename;
        
        RAISE NOTICE 'Processing %.%', target_schema, target_table;
        
        -- Add is_deleted column if it doesn't exist
        IF NOT EXISTS (
            SELECT FROM information_schema.columns 
            WHERE table_schema = target_schema 
            AND table_name = target_table 
            AND column_name = 'is_deleted'
        ) THEN
            EXECUTE format('ALTER TABLE %I.%I ADD COLUMN is_deleted BOOLEAN DEFAULT false NOT NULL', 
                          target_schema, target_table);
            RAISE NOTICE 'Added is_deleted column to %.%', target_schema, target_table;
        END IF;
        
    END LOOP;
    
    RAISE NOTICE 'BaseEntity columns added to all schemas successfully';
END
$$;