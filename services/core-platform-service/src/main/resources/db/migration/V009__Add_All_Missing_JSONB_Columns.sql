-- Migration: Add all missing JSONB columns across Service Template entities
-- Version: V009
-- Description: Comprehensive migration to add all missing JSONB columns for complete schema compliance

-- Add all missing JSONB columns across Service Template entities
DO $$
BEGIN
    -- POLICIES TABLE - Add missing JSONB columns
    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'policies' 
        AND column_name = 'cancellation_config'
    ) THEN
        ALTER TABLE core_schema.policies 
        ADD COLUMN cancellation_config JSONB;
        RAISE NOTICE 'Added cancellation_config column to policies';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'policies' 
        AND column_name = 'fulfillment_config'
    ) THEN
        ALTER TABLE core_schema.policies 
        ADD COLUMN fulfillment_config JSONB;
        RAISE NOTICE 'Added fulfillment_config column to policies';
    END IF;

    -- CONSENT_LETTER_TEMPLATES TABLE - Add missing JSONB columns
    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'consent_letter_templates' 
        AND column_name = 'content'
    ) THEN
        ALTER TABLE core_schema.consent_letter_templates 
        ADD COLUMN content JSONB DEFAULT '{}'::jsonb NOT NULL;
        RAISE NOTICE 'Added content column to consent_letter_templates';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'consent_letter_templates' 
        AND column_name = 'legal_compliance'
    ) THEN
        ALTER TABLE core_schema.consent_letter_templates 
        ADD COLUMN legal_compliance JSONB DEFAULT '{}'::jsonb;
        RAISE NOTICE 'Added legal_compliance column to consent_letter_templates';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'consent_letter_templates' 
        AND column_name = 'variable_configuration'
    ) THEN
        ALTER TABLE core_schema.consent_letter_templates 
        ADD COLUMN variable_configuration JSONB DEFAULT '{}'::jsonb;
        RAISE NOTICE 'Added variable_configuration column to consent_letter_templates';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'consent_letter_templates' 
        AND column_name = 'otp_approval_config'
    ) THEN
        ALTER TABLE core_schema.consent_letter_templates 
        ADD COLUMN otp_approval_config JSONB DEFAULT '{}'::jsonb;
        RAISE NOTICE 'Added otp_approval_config column to consent_letter_templates';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'consent_letter_templates' 
        AND column_name = 'translations'
    ) THEN
        ALTER TABLE core_schema.consent_letter_templates 
        ADD COLUMN translations JSONB DEFAULT '{}'::jsonb;
        RAISE NOTICE 'Added translations column to consent_letter_templates';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'consent_letter_templates' 
        AND column_name = 'usage_analytics'
    ) THEN
        ALTER TABLE core_schema.consent_letter_templates 
        ADD COLUMN usage_analytics JSONB DEFAULT '{}'::jsonb;
        RAISE NOTICE 'Added usage_analytics column to consent_letter_templates';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'consent_letter_templates' 
        AND column_name = 'metadata'
    ) THEN
        ALTER TABLE core_schema.consent_letter_templates 
        ADD COLUMN metadata JSONB DEFAULT '{}'::jsonb;
        RAISE NOTICE 'Added metadata column to consent_letter_templates';
    END IF;

    -- SERVICE_PROPERTIES TABLE - Add missing JSONB columns
    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'service_properties' 
        AND column_name = 'options'
    ) THEN
        ALTER TABLE core_schema.service_properties 
        ADD COLUMN options JSONB DEFAULT '[]'::jsonb;
        RAISE NOTICE 'Added options column to service_properties';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'service_properties' 
        AND column_name = 'validation'
    ) THEN
        ALTER TABLE core_schema.service_properties 
        ADD COLUMN validation JSONB DEFAULT '{}'::jsonb;
        RAISE NOTICE 'Added validation column to service_properties';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'service_properties' 
        AND column_name = 'display_config'
    ) THEN
        ALTER TABLE core_schema.service_properties 
        ADD COLUMN display_config JSONB DEFAULT '{}'::jsonb;
        RAISE NOTICE 'Added display_config column to service_properties';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'service_properties' 
        AND column_name = 'business_rules'
    ) THEN
        ALTER TABLE core_schema.service_properties 
        ADD COLUMN business_rules JSONB DEFAULT '{}'::jsonb;
        RAISE NOTICE 'Added business_rules column to service_properties';
    END IF;

    -- BOOKING_UNITS TABLE - Add missing JSONB columns
    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'booking_units' 
        AND column_name = 'pricing'
    ) THEN
        ALTER TABLE core_schema.booking_units 
        ADD COLUMN pricing JSONB DEFAULT '{}'::jsonb;
        RAISE NOTICE 'Added pricing column to booking_units';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'booking_units' 
        AND column_name = 'availability'
    ) THEN
        ALTER TABLE core_schema.booking_units 
        ADD COLUMN availability JSONB DEFAULT '{}'::jsonb;
        RAISE NOTICE 'Added availability column to booking_units';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'booking_units' 
        AND column_name = 'capacity_config'
    ) THEN
        ALTER TABLE core_schema.booking_units 
        ADD COLUMN capacity_config JSONB DEFAULT '{}'::jsonb;
        RAISE NOTICE 'Added capacity_config column to booking_units';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'booking_units' 
        AND column_name = 'location_data'
    ) THEN
        ALTER TABLE core_schema.booking_units 
        ADD COLUMN location_data JSONB DEFAULT '{}'::jsonb;
        RAISE NOTICE 'Added location_data column to booking_units';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'booking_units' 
        AND column_name = 'resource_requirements'
    ) THEN
        ALTER TABLE core_schema.booking_units 
        ADD COLUMN resource_requirements JSONB DEFAULT '{}'::jsonb;
        RAISE NOTICE 'Added resource_requirements column to booking_units';
    END IF;

    -- BUSINESS_TEMPLATES TABLE - Add missing JSONB columns
    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'business_templates' 
        AND column_name = 'service_config'
    ) THEN
        ALTER TABLE core_schema.business_templates 
        ADD COLUMN service_config JSONB DEFAULT '{}'::jsonb;
        RAISE NOTICE 'Added service_config column to business_templates';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'business_templates' 
        AND column_name = 'pricing_model'
    ) THEN
        ALTER TABLE core_schema.business_templates 
        ADD COLUMN pricing_model JSONB DEFAULT '{}'::jsonb;
        RAISE NOTICE 'Added pricing_model column to business_templates';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'business_templates' 
        AND column_name = 'availability_rules'
    ) THEN
        ALTER TABLE core_schema.business_templates 
        ADD COLUMN availability_rules JSONB DEFAULT '{}'::jsonb;
        RAISE NOTICE 'Added availability_rules column to business_templates';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'business_templates' 
        AND column_name = 'operational_config'
    ) THEN
        ALTER TABLE core_schema.business_templates 
        ADD COLUMN operational_config JSONB DEFAULT '{}'::jsonb;
        RAISE NOTICE 'Added operational_config column to business_templates';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'business_templates' 
        AND column_name = 'branding'
    ) THEN
        ALTER TABLE core_schema.business_templates 
        ADD COLUMN branding JSONB DEFAULT '{}'::jsonb;
        RAISE NOTICE 'Added branding column to business_templates';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'business_templates' 
        AND column_name = 'integration_config'
    ) THEN
        ALTER TABLE core_schema.business_templates 
        ADD COLUMN integration_config JSONB DEFAULT '{}'::jsonb;
        RAISE NOTICE 'Added integration_config column to business_templates';
    END IF;

    -- SERVICE_TEMPLATES TABLE - Add missing JSONB columns
    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'service_templates' 
        AND column_name = 'metadata'
    ) THEN
        ALTER TABLE core_schema.service_templates 
        ADD COLUMN metadata JSONB DEFAULT '{}'::jsonb;
        RAISE NOTICE 'Added metadata column to service_templates';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'service_templates' 
        AND column_name = 'workflow_config'
    ) THEN
        ALTER TABLE core_schema.service_templates 
        ADD COLUMN workflow_config JSONB DEFAULT '{}'::jsonb;
        RAISE NOTICE 'Added workflow_config column to service_templates';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'service_templates' 
        AND column_name = 'integration_settings'
    ) THEN
        ALTER TABLE core_schema.service_templates 
        ADD COLUMN integration_settings JSONB DEFAULT '{}'::jsonb;
        RAISE NOTICE 'Added integration_settings column to service_templates';
    END IF;

    IF NOT EXISTS (
        SELECT FROM information_schema.columns 
        WHERE table_schema = 'core_schema' 
        AND table_name = 'service_templates' 
        AND column_name = 'validation_rules'
    ) THEN
        ALTER TABLE core_schema.service_templates 
        ADD COLUMN validation_rules JSONB DEFAULT '{}'::jsonb;
        RAISE NOTICE 'Added validation_rules column to service_templates';
    END IF;

    RAISE NOTICE 'All missing JSONB columns have been added successfully';

END
$$;