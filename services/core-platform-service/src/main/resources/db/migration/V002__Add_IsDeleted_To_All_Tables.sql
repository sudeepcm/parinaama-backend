-- Migration: Add is_deleted column to all remaining tables
-- Version: V002
-- Description: Add is_deleted column to all existing tables that inherit from BaseEntity

-- Dynamic procedure to add is_deleted column to all tables in multiple schemas
DO $$
DECLARE
    rec record;
    schema_name text;
    table_name text;
BEGIN
    -- Loop through all tables in auth_schema and core_schema
    FOR rec IN 
        SELECT schemaname, tablename 
        FROM pg_tables 
        WHERE schemaname IN ('auth_schema', 'core_schema')
        ORDER BY schemaname, tablename
    LOOP
        schema_name := rec.schemaname;
        table_name := rec.tablename;
        
        -- Skip flyway schema history table
        CONTINUE WHEN table_name = 'flyway_schema_history';
        
        -- Check if is_deleted column doesn't exist and add it
        IF NOT EXISTS (
            SELECT FROM information_schema.columns 
            WHERE table_schema = schema_name 
            AND table_name = table_name 
            AND column_name = 'is_deleted'
        ) THEN
            -- Add is_deleted column with default false
            EXECUTE format('ALTER TABLE %I.%I ADD COLUMN is_deleted BOOLEAN NOT NULL DEFAULT false', 
                          schema_name, table_name);
            
            RAISE NOTICE 'Added is_deleted column to %.%', schema_name, table_name;
        ELSE
            RAISE NOTICE 'Column is_deleted already exists in %.%', schema_name, table_name;
        END IF;
    END LOOP;
END
$$;