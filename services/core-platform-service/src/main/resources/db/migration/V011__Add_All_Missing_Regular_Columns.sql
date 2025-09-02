-- Migration: Add all missing regular (non-JSONB) columns across Service Template entities
-- Version: V011
-- Description: Add missing String, Boolean, Integer columns for complete schema compliance

-- Add all missing regular columns across Service Template entities
DO $$
BEGIN
    -- POLICIES TABLE - Add missing regular columns
    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'policies' 
        AND column_name = 'template_version'
    ) THEN
        ALTER TABLE core_schema.policies 
        ADD COLUMN template_version VARCHAR(20) DEFAULT '1.0.0';
        RAISE NOTICE 'Added template_version column to policies';
    END IF;

    -- CONSENT_LETTER_TEMPLATES TABLE - Add missing regular columns
    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'consent_letter_templates' 
        AND column_name = 'language'
    ) THEN
        ALTER TABLE core_schema.consent_letter_templates 
        ADD COLUMN language VARCHAR(10) DEFAULT 'en' NOT NULL;
        RAISE NOTICE 'Added language column to consent_letter_templates';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'consent_letter_templates' 
        AND column_name = 'template_version'
    ) THEN
        ALTER TABLE core_schema.consent_letter_templates 
        ADD COLUMN template_version VARCHAR(20) DEFAULT '1.0.0';
        RAISE NOTICE 'Added template_version column to consent_letter_templates';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'consent_letter_templates' 
        AND column_name = 'status'
    ) THEN
        ALTER TABLE core_schema.consent_letter_templates 
        ADD COLUMN status VARCHAR(50) DEFAULT 'DRAFT';
        RAISE NOTICE 'Added status column to consent_letter_templates';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'consent_letter_templates' 
        AND column_name = 'template_type'
    ) THEN
        ALTER TABLE core_schema.consent_letter_templates 
        ADD COLUMN template_type VARCHAR(50) NOT NULL DEFAULT 'CUSTOM';
        RAISE NOTICE 'Added template_type column to consent_letter_templates';
    END IF;

    -- DYNAMIC_FIELDS TABLE - Add missing regular columns
    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'dynamic_fields' 
        AND column_name = 'group_id'
    ) THEN
        ALTER TABLE core_schema.dynamic_fields 
        ADD COLUMN group_id VARCHAR(50);
        RAISE NOTICE 'Added group_id column to dynamic_fields';
    END IF;

    -- BOOKING_UNITS TABLE - Add missing regular columns
    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'booking_units' 
        AND column_name = 'status'
    ) THEN
        ALTER TABLE core_schema.booking_units 
        ADD COLUMN status VARCHAR(50) DEFAULT 'ACTIVE';
        RAISE NOTICE 'Added status column to booking_units';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'booking_units' 
        AND column_name = 'duration_minutes'
    ) THEN
        ALTER TABLE core_schema.booking_units 
        ADD COLUMN duration_minutes INTEGER DEFAULT 60;
        RAISE NOTICE 'Added duration_minutes column to booking_units';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'booking_units' 
        AND column_name = 'max_capacity'
    ) THEN
        ALTER TABLE core_schema.booking_units 
        ADD COLUMN max_capacity INTEGER DEFAULT 1;
        RAISE NOTICE 'Added max_capacity column to booking_units';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'booking_units' 
        AND column_name = 'buffer_time_minutes'
    ) THEN
        ALTER TABLE core_schema.booking_units 
        ADD COLUMN buffer_time_minutes INTEGER DEFAULT 0;
        RAISE NOTICE 'Added buffer_time_minutes column to booking_units';
    END IF;

    -- BUSINESS_TEMPLATES TABLE - Add missing regular columns
    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'business_templates' 
        AND column_name = 'template_version'
    ) THEN
        ALTER TABLE core_schema.business_templates 
        ADD COLUMN template_version VARCHAR(20) DEFAULT '1.0.0';
        RAISE NOTICE 'Added template_version column to business_templates';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'business_templates' 
        AND column_name = 'category'
    ) THEN
        ALTER TABLE core_schema.business_templates 
        ADD COLUMN category VARCHAR(100) DEFAULT 'GENERAL';
        RAISE NOTICE 'Added category column to business_templates';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'business_templates' 
        AND column_name = 'target_audience'
    ) THEN
        ALTER TABLE core_schema.business_templates 
        ADD COLUMN target_audience VARCHAR(100) DEFAULT 'ALL';
        RAISE NOTICE 'Added target_audience column to business_templates';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'business_templates' 
        AND column_name = 'complexity_level'
    ) THEN
        ALTER TABLE core_schema.business_templates 
        ADD COLUMN complexity_level VARCHAR(50) DEFAULT 'BASIC';
        RAISE NOTICE 'Added complexity_level column to business_templates';
    END IF;

    -- DOCUMENT_REQUIREMENTS TABLE - Add missing regular columns
    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'document_requirements' 
        AND column_name = 'document_type'
    ) THEN
        ALTER TABLE core_schema.document_requirements 
        ADD COLUMN document_type VARCHAR(50) NOT NULL DEFAULT 'OTHER';
        RAISE NOTICE 'Added document_type column to document_requirements';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'document_requirements' 
        AND column_name = 'required'
    ) THEN
        ALTER TABLE core_schema.document_requirements 
        ADD COLUMN required BOOLEAN DEFAULT true;
        RAISE NOTICE 'Added required column to document_requirements';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'document_requirements' 
        AND column_name = 'category'
    ) THEN
        ALTER TABLE core_schema.document_requirements 
        ADD COLUMN category VARCHAR(50) DEFAULT 'CUSTOMER';
        RAISE NOTICE 'Added category column to document_requirements';
    END IF;

    -- SERVICE_PROPERTIES TABLE - Add missing regular columns
    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'service_properties' 
        AND column_name = 'property_type'
    ) THEN
        ALTER TABLE core_schema.service_properties 
        ADD COLUMN property_type VARCHAR(50) NOT NULL DEFAULT 'TEXT';
        RAISE NOTICE 'Added property_type column to service_properties';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'service_properties' 
        AND column_name = 'required'
    ) THEN
        ALTER TABLE core_schema.service_properties 
        ADD COLUMN required BOOLEAN DEFAULT false;
        RAISE NOTICE 'Added required column to service_properties';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'service_properties' 
        AND column_name = 'display_order'
    ) THEN
        ALTER TABLE core_schema.service_properties 
        ADD COLUMN display_order INTEGER DEFAULT 0;
        RAISE NOTICE 'Added display_order column to service_properties';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'service_properties' 
        AND column_name = 'category'
    ) THEN
        ALTER TABLE core_schema.service_properties 
        ADD COLUMN category VARCHAR(100) DEFAULT 'GENERAL';
        RAISE NOTICE 'Added category column to service_properties';
    END IF;

    -- SERVICE_TEMPLATES TABLE - Add missing regular columns
    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'service_templates' 
        AND column_name = 'template_version'
    ) THEN
        ALTER TABLE core_schema.service_templates 
        ADD COLUMN template_version VARCHAR(20) DEFAULT '1.0.0';
        RAISE NOTICE 'Added template_version column to service_templates';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'service_templates' 
        AND column_name = 'category'
    ) THEN
        ALTER TABLE core_schema.service_templates 
        ADD COLUMN category VARCHAR(100);
        RAISE NOTICE 'Added category column to service_templates';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'service_templates' 
        AND column_name = 'service_type'
    ) THEN
        ALTER TABLE core_schema.service_templates 
        ADD COLUMN service_type VARCHAR(100);
        RAISE NOTICE 'Added service_type column to service_templates';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'service_templates' 
        AND column_name = 'status'
    ) THEN
        ALTER TABLE core_schema.service_templates 
        ADD COLUMN status VARCHAR(50) DEFAULT 'DRAFT';
        RAISE NOTICE 'Added status column to service_templates';
    END IF;

    RAISE NOTICE 'All missing regular columns have been added successfully';

END
$$;