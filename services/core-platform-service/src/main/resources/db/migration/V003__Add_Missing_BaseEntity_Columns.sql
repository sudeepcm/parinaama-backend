-- Migration: Add missing BaseEntity columns to all tables
-- Version: V003
-- Description: Add created_by, updated_by, version columns to all existing tables

-- Add missing BaseEntity columns to all tables
DO $$
DECLARE
    rec record;
    target_schema text;
    target_table text;
BEGIN
    -- Loop through all tables in auth_schema and core_schema
    FOR rec IN 
        SELECT schemaname, tablename 
        FROM pg_tables 
        WHERE schemaname IN ('auth_schema', 'core_schema')
        AND tablename != 'flyway_schema_history'
        ORDER BY schemaname, tablename
    LOOP
        target_schema := rec.schemaname;
        target_table := rec.tablename;
        
        RAISE NOTICE 'Processing %.%', target_schema, target_table;
        
        -- Add created_by column if it doesn't exist
        IF NOT EXISTS (
            SELECT FROM information_schema.columns 
            WHERE table_schema = target_schema 
            AND table_name = target_table 
            AND column_name = 'created_by'
        ) THEN
            EXECUTE format('ALTER TABLE %I.%I ADD COLUMN created_by VARCHAR(255)', 
                          target_schema, target_table);
            RAISE NOTICE 'Added created_by column to %.%', target_schema, target_table;
        END IF;
        
        -- Add updated_by column if it doesn't exist
        IF NOT EXISTS (
            SELECT FROM information_schema.columns 
            WHERE table_schema = target_schema 
            AND table_name = target_table 
            AND column_name = 'updated_by'
        ) THEN
            EXECUTE format('ALTER TABLE %I.%I ADD COLUMN updated_by VARCHAR(255)', 
                          target_schema, target_table);
            RAISE NOTICE 'Added updated_by column to %.%', target_schema, target_table;
        END IF;
        
        -- Add version column if it doesn't exist
        IF NOT EXISTS (
            SELECT FROM information_schema.columns 
            WHERE table_schema = target_schema 
            AND table_name = target_table 
            AND column_name = 'version'
        ) THEN
            EXECUTE format('ALTER TABLE %I.%I ADD COLUMN version BIGINT DEFAULT 0', 
                          target_schema, target_table);
            RAISE NOTICE 'Added version column to %.%', target_schema, target_table;
        END IF;
        
    END LOOP;
END
$$;