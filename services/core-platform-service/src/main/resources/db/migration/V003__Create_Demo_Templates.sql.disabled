-- Migration: Create Demo Business and Service Templates
-- Version: V001
-- Description: Creates demo templates for testing and development

-- Insert demo business templates
INSERT INTO core_schema.business_templates (
    id,
    name,
    version,
    category,
    description,
    icon,
    sort_order,
    status,
    created_by,
    created_at,
    updated_at
) VALUES 
(
    'bt_temple_001',
    'Hindu Temple Business Template',
    '1.0.0',
    'religious_institution',
    'Comprehensive template for Hindu temples offering prayer services, hall bookings, and guest accommodations',
    '🏛️',
    1,
    'ACTIVE',
    'user_platform_admin_001',
    NOW(),
    NOW()
),
(
    'bt_hotel_001',
    'Hotel Business Template',
    '1.2.0',
    'hospitality',
    'Complete template for hotels and guest houses with room booking and additional services',
    '🏨',
    2,
    'ACTIVE',
    'user_platform_admin_001',
    NOW(),
    NOW()
),
(
    'bt_restaurant_001',
    'Restaurant Business Template',
    '1.0.0',
    'food_service',
    'Template for restaurants, cafes, and food service businesses',
    '🍽️',
    3,
    'DRAFT',
    'user_admin_001',
    NOW(),
    NOW()
);

-- Insert demo service templates
INSERT INTO core_schema.service_templates (
    id,
    name,
    description,
    category,
    icon,
    policies,
    status,
    created_by,
    created_at,
    updated_at
) VALUES 
(
    'st_pooja_001',
    'Pooja Service',
    'Religious prayer service template',
    'religious',
    '🙏',
    'Flexible cancellation, No documents required',
    'ACTIVE',
    'user_platform_admin_001',
    NOW(),
    NOW()
),
(
    'st_hall_booking_001',
    'Hall Booking',
    'Event hall rental service',
    'venue',
    '🏛️',
    '48hr cancellation, ID required',
    'ACTIVE',
    'user_platform_admin_001',
    NOW(),
    NOW()
),
(
    'st_room_booking_001',
    'Room Booking',
    'Hotel room reservation service',
    'hospitality',
    '🏠',
    '24hr cancellation, ID + Address proof',
    'ACTIVE',
    'user_platform_admin_001',
    NOW(),
    NOW()
),
(
    'st_food_service_001',
    'Food Service',
    'Restaurant dining service',
    'food',
    '🍽️',
    '2hr cancellation, No documents',
    'ACTIVE',
    'user_platform_admin_001',
    NOW(),
    NOW()
),
(
    'st_table_booking_001',
    'Table Booking',
    'Restaurant table reservation',
    'food',
    '🪑',
    '2hr cancellation, Phone verification',
    'ACTIVE',
    'user_platform_admin_001',
    NOW(),
    NOW()
),
(
    'st_catering_001',
    'Catering Service',
    'Event catering service',
    'food',
    '🥘',
    '24hr cancellation, Advance payment',
    'ACTIVE',
    'user_platform_admin_001',
    NOW(),
    NOW()
);

-- Insert custom fields for temple template
INSERT INTO core_schema.custom_fields (
    id,
    business_template_id,
    name,
    label,
    field_type,
    required,
    validation_rules,
    description,
    placeholder,
    sort_order,
    is_system,
    created_at,
    updated_at
) VALUES 
(
    'field_temple_deity',
    'bt_temple_001',
    'deityName',
    'Main Deity Name',
    'TEXT',
    true,
    '{"minLength": 2, "maxLength": 100}',
    'Name of the primary deity worshipped',
    'e.g., Lord Ganesha',
    0,
    false,
    NOW(),
    NOW()
),
(
    'field_temple_type',
    'bt_temple_001',
    'templeType',
    'Temple Type',
    'DROPDOWN',
    false,
    '{}',
    'Type of religious institution',
    null,
    1,
    false,
    NOW(),
    NOW()
),
(
    'field_temple_year',
    'bt_temple_001',
    'establishedYear',
    'Established Year',
    'NUMBER',
    false,
    '{"min": 1000, "max": 2024}',
    'Year when the temple was established',
    'e.g., 1965',
    2,
    false,
    NOW(),
    NOW()
),
(
    'field_temple_timings',
    'bt_temple_001',
    'dailyTimings',
    'Daily Opening Hours',
    'TEXTAREA',
    true,
    '{"maxLength": 200}',
    'Temple opening and closing timings',
    'Morning: 6:00 AM - 12:00 PM\nEvening: 4:00 PM - 9:00 PM',
    3,
    false,
    NOW(),
    NOW()
);

-- Insert custom field options for temple type dropdown
INSERT INTO core_schema.field_options (
    id,
    custom_field_id,
    value,
    label,
    sort_order,
    created_at,
    updated_at
) VALUES 
(
    'opt_temple_hindu',
    'field_temple_type',
    'hindu',
    'Hindu Temple',
    0,
    NOW(),
    NOW()
),
(
    'opt_temple_jain',
    'field_temple_type',
    'jain',
    'Jain Temple',
    1,
    NOW(),
    NOW()
),
(
    'opt_temple_buddhist',
    'field_temple_type',
    'buddhist',
    'Buddhist Temple',
    2,
    NOW(),
    NOW()
);

-- Insert custom fields for hotel template
INSERT INTO core_schema.custom_fields (
    id,
    business_template_id,
    name,
    label,
    field_type,
    required,
    validation_rules,
    description,
    placeholder,
    sort_order,
    is_system,
    created_at,
    updated_at
) VALUES 
(
    'field_hotel_rating',
    'bt_hotel_001',
    'hotelStarRating',
    'Star Rating',
    'DROPDOWN',
    true,
    '{}',
    'Official star rating of the hotel',
    null,
    0,
    false,
    NOW(),
    NOW()
),
(
    'field_hotel_rooms',
    'bt_hotel_001',
    'totalRooms',
    'Total Number of Rooms',
    'NUMBER',
    true,
    '{"min": 1, "max": 1000}',
    'Total number of rooms available',
    'e.g., 25',
    1,
    false,
    NOW(),
    NOW()
),
(
    'field_hotel_amenities',
    'bt_hotel_001',
    'amenities',
    'Hotel Amenities',
    'CHECKBOX',
    false,
    '{}',
    'Available amenities and facilities',
    null,
    2,
    false,
    NOW(),
    NOW()
);

-- Insert options for hotel star rating
INSERT INTO core_schema.field_options (
    id,
    custom_field_id,
    value,
    label,
    sort_order,
    created_at,
    updated_at
) VALUES 
('opt_star_1', 'field_hotel_rating', '1', '1 Star', 0, NOW(), NOW()),
('opt_star_2', 'field_hotel_rating', '2', '2 Star', 1, NOW(), NOW()),
('opt_star_3', 'field_hotel_rating', '3', '3 Star', 2, NOW(), NOW()),
('opt_star_4', 'field_hotel_rating', '4', '4 Star', 3, NOW(), NOW()),
('opt_star_5', 'field_hotel_rating', '5', '5 Star', 4, NOW(), NOW());

-- Insert options for hotel amenities
INSERT INTO core_schema.field_options (
    id,
    custom_field_id,
    value,
    label,
    sort_order,
    created_at,
    updated_at
) VALUES 
('opt_amenity_wifi', 'field_hotel_amenities', 'wifi', 'Free WiFi', 0, NOW(), NOW()),
('opt_amenity_parking', 'field_hotel_amenities', 'parking', 'Parking', 1, NOW(), NOW()),
('opt_amenity_restaurant', 'field_hotel_amenities', 'restaurant', 'Restaurant', 2, NOW(), NOW()),
('opt_amenity_spa', 'field_hotel_amenities', 'spa', 'Spa Services', 3, NOW(), NOW()),
('opt_amenity_gym', 'field_hotel_amenities', 'gym', 'Fitness Center', 4, NOW(), NOW()),
('opt_amenity_pool', 'field_hotel_amenities', 'pool', 'Swimming Pool', 5, NOW(), NOW());