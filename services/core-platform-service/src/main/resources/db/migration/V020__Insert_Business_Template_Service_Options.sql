-- Insert initial business template service options data
-- These are simple service template options that appear in business template creation

-- Insert service options for each business category
INSERT INTO core_schema.business_template_service_options (id, code, name, description, category_code, icon, color, is_active, is_deleted, display_order, created_at, updated_at)
VALUES 
    -- GENERAL category
    (gen_random_uuid(), 'BASIC_SERVICE', 'Basic Service Template', 'A basic service template for general use', 'GENERAL', 'build', '#607D8B', true, false, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'CONSULTATION_SERVICE', 'Consultation Service', 'Professional consultation and advisory services', 'GENERAL', 'support_agent', '#9C27B0', true, false, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    
    -- FOOD_AND_BEVERAGE category
    (gen_random_uuid(), 'RESTAURANT_SERVICE', 'Food & Beverage Template', 'Service template for restaurants and food services', 'FOOD_AND_BEVERAGE', 'restaurant', '#FF6B35', true, false, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'DELIVERY_SERVICE', 'Food Delivery Service', 'Home delivery and takeaway food services', 'FOOD_AND_BEVERAGE', 'delivery_dining', '#FF5722', true, false, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'CATERING_SERVICE', 'Catering Service', 'Event catering and bulk food services', 'FOOD_AND_BEVERAGE', 'outdoor_grill', '#FF9800', true, false, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    
    -- BEAUTY_WELLNESS category
    (gen_random_uuid(), 'BEAUTY_SERVICE', 'Beauty & Wellness Template', 'Service template for beauty and wellness businesses', 'BEAUTY_WELLNESS', 'spa', '#9C27B0', true, false, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'SALON_SERVICE', 'Hair & Nail Salon', 'Hair styling, cutting, and nail care services', 'BEAUTY_WELLNESS', 'content_cut', '#E91E63', true, false, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'MASSAGE_SERVICE', 'Massage & Therapy', 'Therapeutic massage and wellness treatments', 'BEAUTY_WELLNESS', 'self_improvement', '#673AB7', true, false, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    
    -- HOME_SERVICES category
    (gen_random_uuid(), 'HOME_REPAIR_SERVICE', 'Home Repair Service', 'General home repairs and maintenance', 'HOME_SERVICES', 'home_repair_service', '#4CAF50', true, false, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'CLEANING_SERVICE', 'Cleaning Service', 'Home and office cleaning services', 'HOME_SERVICES', 'cleaning_services', '#8BC34A', true, false, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'PLUMBING_SERVICE', 'Plumbing Service', 'Water supply, drainage, and plumbing repairs', 'HOME_SERVICES', 'plumbing', '#00BCD4', true, false, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'ELECTRICAL_SERVICE', 'Electrical Service', 'Electrical installations and repairs', 'HOME_SERVICES', 'electric_bolt', '#FFC107', true, false, 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    
    -- RETAIL category
    (gen_random_uuid(), 'RETAIL_STORE_SERVICE', 'Retail Store Service', 'General retail and merchandise sales', 'RETAIL', 'store', '#2196F3', true, false, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'ONLINE_STORE_SERVICE', 'Online Store Service', 'E-commerce and online retail services', 'RETAIL', 'shopping_cart', '#03A9F4', true, false, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    
    -- HEALTHCARE category
    (gen_random_uuid(), 'MEDICAL_SERVICE', 'Medical Service', 'General medical consultations and treatments', 'HEALTHCARE', 'local_hospital', '#F44336', true, false, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'DENTAL_SERVICE', 'Dental Service', 'Dental care and oral health services', 'HEALTHCARE', 'dentistry', '#E57373', true, false, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'PHARMACY_SERVICE', 'Pharmacy Service', 'Medicine dispensing and pharmaceutical services', 'HEALTHCARE', 'local_pharmacy', '#FF5252', true, false, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    
    -- EDUCATION category
    (gen_random_uuid(), 'TUTORING_SERVICE', 'Tutoring Service', 'Private tutoring and educational support', 'EDUCATION', 'school', '#FF9800', true, false, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'TRAINING_SERVICE', 'Training Service', 'Skill development and professional training', 'EDUCATION', 'psychology', '#FFC107', true, false, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    
    -- PROFESSIONAL_SERVICES category
    (gen_random_uuid(), 'LEGAL_SERVICE', 'Legal Service', 'Legal consultation and advisory services', 'PROFESSIONAL_SERVICES', 'gavel', '#607D8B', true, false, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'ACCOUNTING_SERVICE', 'Accounting Service', 'Bookkeeping and financial accounting services', 'PROFESSIONAL_SERVICES', 'account_balance_wallet', '#795548', true, false, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'CONSULTING_SERVICE', 'Business Consulting', 'Business strategy and management consulting', 'PROFESSIONAL_SERVICES', 'business_center', '#9E9E9E', true, false, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    
    -- TRANSPORTATION category
    (gen_random_uuid(), 'TAXI_SERVICE', 'Taxi Service', 'Passenger transportation and cab services', 'TRANSPORTATION', 'local_taxi', '#795548', true, false, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'DELIVERY_TRANSPORT_SERVICE', 'Delivery Service', 'Goods delivery and logistics services', 'TRANSPORTATION', 'local_shipping', '#FF5722', true, false, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    
    -- ENTERTAINMENT category
    (gen_random_uuid(), 'EVENT_SERVICE', 'Event Planning', 'Event planning and management services', 'ENTERTAINMENT', 'celebration', '#E91E63', true, false, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'PHOTOGRAPHY_SERVICE', 'Photography Service', 'Professional photography services', 'ENTERTAINMENT', 'photo_camera', '#9C27B0', true, false, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    
    -- TECHNOLOGY category
    (gen_random_uuid(), 'IT_SERVICE', 'IT Support Service', 'Computer and technology support services', 'TECHNOLOGY', 'computer', '#3F51B5', true, false, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'SOFTWARE_SERVICE', 'Software Development', 'Custom software development services', 'TECHNOLOGY', 'developer_mode', '#2196F3', true, false, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);