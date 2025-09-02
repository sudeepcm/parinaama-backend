-- Insert initial business categories data
-- These are common business categories that can be used in business templates

-- Insert main business categories
INSERT INTO core_schema.business_categories (id, name, code, description, icon, color, is_active, is_deleted, display_order, created_at, updated_at)
VALUES 
    (gen_random_uuid(), 'Food & Beverage', 'FOOD_AND_BEVERAGE', 'Restaurants, cafes, food trucks, and food service businesses', 'restaurant', '#FF6B35', true, false, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'Beauty & Wellness', 'BEAUTY_WELLNESS', 'Salons, spas, wellness centers, and personal care services', 'spa', '#9C27B0', true, false, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'Home Services', 'HOME_SERVICES', 'Home repairs, cleaning, maintenance, and household services', 'home_repair_service', '#4CAF50', true, false, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'Retail', 'RETAIL', 'Shops, stores, boutiques, and retail businesses', 'store', '#2196F3', true, false, 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'Healthcare', 'HEALTHCARE', 'Clinics, hospitals, medical practices, and health services', 'local_hospital', '#F44336', true, false, 5, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'Education', 'EDUCATION', 'Schools, training centers, tutoring, and educational services', 'school', '#FF9800', true, false, 6, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'Professional Services', 'PROFESSIONAL_SERVICES', 'Legal, accounting, consulting, and professional services', 'business_center', '#607D8B', true, false, 7, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'Transportation', 'TRANSPORTATION', 'Taxi services, logistics, delivery, and transportation', 'directions_car', '#795548', true, false, 8, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'Entertainment', 'ENTERTAINMENT', 'Event planning, photography, entertainment, and recreation services', 'celebration', '#E91E63', true, false, 9, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'Technology', 'TECHNOLOGY', 'IT services, software development, tech support, and digital services', 'computer', '#3F51B5', true, false, 10, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'Agriculture', 'AGRICULTURE', 'Farming, agricultural services, and agribusiness', 'agriculture', '#8BC34A', true, false, 11, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'Manufacturing', 'MANUFACTURING', 'Production, manufacturing, and industrial services', 'precision_manufacturing', '#9E9E9E', true, false, 12, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'Real Estate', 'REAL_ESTATE', 'Property services, real estate, and construction', 'real_estate_agent', '#FF5722', true, false, 13, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'Finance', 'FINANCE', 'Financial services, insurance, and banking', 'account_balance', '#009688', true, false, 14, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'Sports & Fitness', 'SPORTS_FITNESS', 'Gyms, sports facilities, fitness training, and athletic services', 'fitness_center', '#FF4081', true, false, 15, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Add some localized translations for major Indian languages
-- Malayalam translations
INSERT INTO core_schema.business_category_translations (business_category_id, language_code, translated_name)
SELECT id, 'ml', 
    CASE code
        WHEN 'FOOD_AND_BEVERAGE' THEN 'ഭക്ഷണവും പാനീയങ്ങളും'
        WHEN 'BEAUTY_WELLNESS' THEN 'സൗന്ദര്യവും ആരോഗ്യവും'
        WHEN 'HOME_SERVICES' THEN 'വീട്ടിലെ സേവനങ്ങൾ'
        WHEN 'RETAIL' THEN 'റീട്ടെയിൽ'
        WHEN 'HEALTHCARE' THEN 'ആരോഗ്യ സേവനം'
        WHEN 'EDUCATION' THEN 'വിദ്യാഭ്യാസം'
        WHEN 'PROFESSIONAL_SERVICES' THEN 'പ്രൊഫഷണൽ സേവനങ്ങൾ'
        WHEN 'TRANSPORTATION' THEN 'ഗതാഗതം'
        WHEN 'ENTERTAINMENT' THEN 'വിനോദം'
        WHEN 'TECHNOLOGY' THEN 'സാങ്കേതികവിദ്യ'
        WHEN 'AGRICULTURE' THEN 'കൃഷി'
        WHEN 'MANUFACTURING' THEN 'നിർമ്മാണം'
        WHEN 'REAL_ESTATE' THEN 'റിയൽ എസ്റ്റേറ്റ്'
        WHEN 'FINANCE' THEN 'ധനകാര്യം'
        WHEN 'SPORTS_FITNESS' THEN 'കായികവും ഫിറ്റ്നസും'
    END
FROM core_schema.business_categories 
WHERE code IN ('FOOD_AND_BEVERAGE', 'BEAUTY_WELLNESS', 'HOME_SERVICES', 'RETAIL', 'HEALTHCARE', 'EDUCATION', 'PROFESSIONAL_SERVICES', 'TRANSPORTATION', 'ENTERTAINMENT', 'TECHNOLOGY', 'AGRICULTURE', 'MANUFACTURING', 'REAL_ESTATE', 'FINANCE', 'SPORTS_FITNESS');

-- Hindi translations
INSERT INTO core_schema.business_category_translations (business_category_id, language_code, translated_name)
SELECT id, 'hi', 
    CASE code
        WHEN 'FOOD_AND_BEVERAGE' THEN 'भोजन और पेय'
        WHEN 'BEAUTY_WELLNESS' THEN 'सौंदर्य और कल्याण'
        WHEN 'HOME_SERVICES' THEN 'घरेलू सेवाएं'
        WHEN 'RETAIL' THEN 'खुदरा'
        WHEN 'HEALTHCARE' THEN 'स्वास्थ्य सेवा'
        WHEN 'EDUCATION' THEN 'शिक्षा'
        WHEN 'PROFESSIONAL_SERVICES' THEN 'पेशेवर सेवाएं'
        WHEN 'TRANSPORTATION' THEN 'परिवहन'
        WHEN 'ENTERTAINMENT' THEN 'मनोरंजन'
        WHEN 'TECHNOLOGY' THEN 'प्रौद्योगिकी'
        WHEN 'AGRICULTURE' THEN 'कृषि'
        WHEN 'MANUFACTURING' THEN 'विनिर्माण'
        WHEN 'REAL_ESTATE' THEN 'रियल एस्टेट'
        WHEN 'FINANCE' THEN 'वित्त'
        WHEN 'SPORTS_FITNESS' THEN 'खेल और फिटनेस'
    END
FROM core_schema.business_categories 
WHERE code IN ('FOOD_AND_BEVERAGE', 'BEAUTY_WELLNESS', 'HOME_SERVICES', 'RETAIL', 'HEALTHCARE', 'EDUCATION', 'PROFESSIONAL_SERVICES', 'TRANSPORTATION', 'ENTERTAINMENT', 'TECHNOLOGY', 'AGRICULTURE', 'MANUFACTURING', 'REAL_ESTATE', 'FINANCE', 'SPORTS_FITNESS');

-- Tamil translations
INSERT INTO core_schema.business_category_translations (business_category_id, language_code, translated_name)
SELECT id, 'ta', 
    CASE code
        WHEN 'FOOD_AND_BEVERAGE' THEN 'உணவு மற்றும் பானங்கள்'
        WHEN 'BEAUTY_WELLNESS' THEN 'அழகு மற்றும் நல்வாழ்வு'
        WHEN 'HOME_SERVICES' THEN 'வீட்டு சேவைகள்'
        WHEN 'RETAIL' THEN 'சில்லறை'
        WHEN 'HEALTHCARE' THEN 'சுகாதார சேவை'
        WHEN 'EDUCATION' THEN 'கல்வி'
        WHEN 'PROFESSIONAL_SERVICES' THEN 'தொழில்முறை சேவைகள்'
        WHEN 'TRANSPORTATION' THEN 'போக்குவரத்து'
        WHEN 'ENTERTAINMENT' THEN 'பொழுதுபோக்கு'
        WHEN 'TECHNOLOGY' THEN 'தொழில்நுட்பம்'
        WHEN 'AGRICULTURE' THEN 'விவசாயம்'
        WHEN 'MANUFACTURING' THEN 'உற்பத்தி'
        WHEN 'REAL_ESTATE' THEN 'ரியல் எஸ்டேட்'
        WHEN 'FINANCE' THEN 'நிதி'
        WHEN 'SPORTS_FITNESS' THEN 'விளையாட்டு மற்றும் உடற்பயிற்சி'
    END
FROM core_schema.business_categories 
WHERE code IN ('FOOD_AND_BEVERAGE', 'BEAUTY_WELLNESS', 'HOME_SERVICES', 'RETAIL', 'HEALTHCARE', 'EDUCATION', 'PROFESSIONAL_SERVICES', 'TRANSPORTATION', 'ENTERTAINMENT', 'TECHNOLOGY', 'AGRICULTURE', 'MANUFACTURING', 'REAL_ESTATE', 'FINANCE', 'SPORTS_FITNESS');