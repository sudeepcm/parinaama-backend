-- Migration: Clear failed migration and fix version column types
-- Version: V008
-- Description: Clear failed migration V007 and properly fix version column types

-- First remove the failed migration record
DELETE FROM core_schema.flyway_schema_history WHERE version = '007';

-- Fix version column types in all Service Template tables
DO $$
DECLARE
    rec record;
    target_schema text;
    target_table text;
BEGIN
    -- Loop through all tables in core_schema
    FOR rec IN 
        SELECT schemaname, tablename 
        FROM pg_tables 
        WHERE schemaname = 'core_schema'
        AND tablename != 'flyway_schema_history'
        ORDER BY tablename
    LOOP
        target_schema := rec.schemaname;
        target_table := rec.tablename;
        
        -- Check if version column exists and has wrong type
        IF EXISTS (
            SELECT FROM information_schema.columns 
            WHERE table_schema = target_schema 
            AND table_name = target_table 
            AND column_name = 'version'
            AND data_type = 'character varying'
        ) THEN
            RAISE NOTICE 'Fixing version column type in %.%', target_schema, target_table;
            
            -- Convert varchar version column to bigint
            -- First set any NULL or empty string values to 0
            EXECUTE format('UPDATE %I.%I SET version = CASE 
                           WHEN version IS NULL OR version = '''' THEN ''0''
                           WHEN version ~ ''^[0-9]+$'' THEN version
                           ELSE ''0'' 
                           END', target_schema, target_table);
            
            -- Drop default, change type, set new default
            BEGIN
                EXECUTE format('ALTER TABLE %I.%I ALTER COLUMN version DROP DEFAULT', 
                              target_schema, target_table);
            EXCEPTION WHEN OTHERS THEN
                -- Continue if no default exists
                NULL;
            END;
                              
            EXECUTE format('ALTER TABLE %I.%I ALTER COLUMN version TYPE BIGINT USING version::bigint', 
                          target_schema, target_table);
                          
            EXECUTE format('ALTER TABLE %I.%I ALTER COLUMN version SET DEFAULT 0', 
                          target_schema, target_table);
                          
            RAISE NOTICE 'Fixed version column type in %.%', target_schema, target_table;
        END IF;
        
    END LOOP;
    
    RAISE NOTICE 'Version column type fix completed for all tables';
END
$$;