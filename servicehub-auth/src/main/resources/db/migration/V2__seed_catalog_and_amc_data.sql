-- ============================================================
-- V2 Seed Data: Categories, SubCategories, AMC Plans & Default Users
-- ============================================================

SET search_path TO servicehub;

-- 1. CATEGORIES
INSERT INTO category (category_name, slug_name, created_at, updated_at, created_by, updated_by, version)
SELECT 'Air Conditioning & HVAC Deep Care', 'ac-repair', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM', 0
WHERE NOT EXISTS (SELECT 1 FROM category WHERE slug_name = 'ac-repair');

INSERT INTO category (category_name, slug_name, created_at, updated_at, created_by, updated_by, version)
SELECT 'Home Care AMC Protection', 'amc', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM', 0
WHERE NOT EXISTS (SELECT 1 FROM category WHERE slug_name = 'amc');

INSERT INTO category (category_name, slug_name, created_at, updated_at, created_by, updated_by, version)
SELECT 'Electrical & Switchgear', 'electrical', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM', 0
WHERE NOT EXISTS (SELECT 1 FROM category WHERE slug_name = 'electrical');

INSERT INTO category (category_name, slug_name, created_at, updated_at, created_by, updated_by, version)
SELECT 'Plumbing & Water Systems', 'plumbing', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM', 0
WHERE NOT EXISTS (SELECT 1 FROM category WHERE slug_name = 'plumbing');

INSERT INTO category (category_name, slug_name, created_at, updated_at, created_by, updated_by, version)
SELECT 'Appliance Diagnostics & Repair', 'appliances', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM', 0
WHERE NOT EXISTS (SELECT 1 FROM category WHERE slug_name = 'appliances');

INSERT INTO category (category_name, slug_name, created_at, updated_at, created_by, updated_by, version)
SELECT 'Full Home Deep Sanitization', 'cleaning', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM', 0
WHERE NOT EXISTS (SELECT 1 FROM category WHERE slug_name = 'cleaning');

INSERT INTO category (category_name, slug_name, created_at, updated_at, created_by, updated_by, version)
SELECT 'Carpentry & Architectural Woodwork', 'carpentry', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM', 0
WHERE NOT EXISTS (SELECT 1 FROM category WHERE slug_name = 'carpentry');

-- 2. SUBCATEGORIES
-- AC / HVAC SubCategories
INSERT INTO sub_category (category_id, subcategory_name, slug_name, requires_quote, base_price, created_at, updated_at, created_by, updated_by, version)
SELECT c.id, 'Foam Jet AC Deep Clean', 'foam-jet-ac-service', false, 599.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM', 0
FROM category c WHERE c.slug_name = 'ac-repair'
AND NOT EXISTS (SELECT 1 FROM sub_category WHERE slug_name = 'foam-jet-ac-service');

INSERT INTO sub_category (category_id, subcategory_name, slug_name, requires_quote, base_price, created_at, updated_at, created_by, updated_by, version)
SELECT c.id, 'Gas Leak Diagnostics & Top-Up', 'gas-leak-topup', false, 1499.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM', 0
FROM category c WHERE c.slug_name = 'ac-repair'
AND NOT EXISTS (SELECT 1 FROM sub_category WHERE slug_name = 'gas-leak-topup');

INSERT INTO sub_category (category_id, subcategory_name, slug_name, requires_quote, base_price, created_at, updated_at, created_by, updated_by, version)
SELECT c.id, 'AC Installation & Uninstallation', 'ac-install-uninstall', false, 799.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM', 0
FROM category c WHERE c.slug_name = 'ac-repair'
AND NOT EXISTS (SELECT 1 FROM sub_category WHERE slug_name = 'ac-install-uninstall');

-- AMC SubCategories
INSERT INTO sub_category (category_id, subcategory_name, slug_name, requires_quote, base_price, created_at, updated_at, created_by, updated_by, version)
SELECT c.id, 'Essential Home Care Plan', 'essential-home-plan', false, 2499.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM', 0
FROM category c WHERE c.slug_name = 'amc'
AND NOT EXISTS (SELECT 1 FROM sub_category WHERE slug_name = 'essential-home-plan');

INSERT INTO sub_category (category_id, subcategory_name, slug_name, requires_quote, base_price, created_at, updated_at, created_by, updated_by, version)
SELECT c.id, 'Complete Care Protection Plan', 'complete-care-plan', false, 4999.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM', 0
FROM category c WHERE c.slug_name = 'amc'
AND NOT EXISTS (SELECT 1 FROM sub_category WHERE slug_name = 'complete-care-plan');

INSERT INTO sub_category (category_id, subcategory_name, slug_name, requires_quote, base_price, created_at, updated_at, created_by, updated_by, version)
SELECT c.id, 'Premium Villa Shield Plan', 'premium-villa-plan', false, 8999.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM', 0
FROM category c WHERE c.slug_name = 'amc'
AND NOT EXISTS (SELECT 1 FROM sub_category WHERE slug_name = 'premium-villa-plan');

-- Electrical SubCategories
INSERT INTO sub_category (category_id, subcategory_name, slug_name, requires_quote, base_price, created_at, updated_at, created_by, updated_by, version)
SELECT c.id, 'Switch & Socket Replacement', 'switch-socket-replacement', false, 199.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM', 0
FROM category c WHERE c.slug_name = 'electrical'
AND NOT EXISTS (SELECT 1 FROM sub_category WHERE slug_name = 'switch-socket-replacement');

INSERT INTO sub_category (category_id, subcategory_name, slug_name, requires_quote, base_price, created_at, updated_at, created_by, updated_by, version)
SELECT c.id, 'MCB & Distribution Box Diagnosis', 'mcb-tripping-audit', false, 349.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM', 0
FROM category c WHERE c.slug_name = 'electrical'
AND NOT EXISTS (SELECT 1 FROM sub_category WHERE slug_name = 'mcb-tripping-audit');

-- Plumbing SubCategories
INSERT INTO sub_category (category_id, subcategory_name, slug_name, requires_quote, base_price, created_at, updated_at, created_by, updated_by, version)
SELECT c.id, 'Tap & Mixer Leak Repair', 'tap-mixer-repair', false, 249.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM', 0
FROM category c WHERE c.slug_name = 'plumbing'
AND NOT EXISTS (SELECT 1 FROM sub_category WHERE slug_name = 'tap-mixer-repair');

INSERT INTO sub_category (category_id, subcategory_name, slug_name, requires_quote, base_price, created_at, updated_at, created_by, updated_by, version)
SELECT c.id, 'Blocked Drain & Waste Pipe Clearing', 'drain-clearing', false, 399.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM', 0
FROM category c WHERE c.slug_name = 'plumbing'
AND NOT EXISTS (SELECT 1 FROM sub_category WHERE slug_name = 'drain-clearing');

-- Appliances SubCategories
INSERT INTO sub_category (category_id, subcategory_name, slug_name, requires_quote, base_price, created_at, updated_at, created_by, updated_by, version)
SELECT c.id, 'Washing Machine Diagnostics', 'washing-machine-service', false, 349.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM', 0
FROM category c WHERE c.slug_name = 'appliances'
AND NOT EXISTS (SELECT 1 FROM sub_category WHERE slug_name = 'washing-machine-service');

INSERT INTO sub_category (category_id, subcategory_name, slug_name, requires_quote, base_price, created_at, updated_at, created_by, updated_by, version)
SELECT c.id, 'RO Water Purifier Filter Care', 'ro-purifier-filter', false, 399.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM', 0
FROM category c WHERE c.slug_name = 'appliances'
AND NOT EXISTS (SELECT 1 FROM sub_category WHERE slug_name = 'ro-purifier-filter');

-- Cleaning SubCategories
INSERT INTO sub_category (category_id, subcategory_name, slug_name, requires_quote, base_price, created_at, updated_at, created_by, updated_by, version)
SELECT c.id, 'Intensive Kitchen Degreasing', 'kitchen-deep-degreasing', false, 999.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM', 0
FROM category c WHERE c.slug_name = 'cleaning'
AND NOT EXISTS (SELECT 1 FROM sub_category WHERE slug_name = 'kitchen-deep-degreasing');

INSERT INTO sub_category (category_id, subcategory_name, slug_name, requires_quote, base_price, created_at, updated_at, created_by, updated_by, version)
SELECT c.id, 'Bathroom Descaling & Scrubbing', 'bathroom-deep-descaling', false, 599.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM', 0
FROM category c WHERE c.slug_name = 'cleaning'
AND NOT EXISTS (SELECT 1 FROM sub_category WHERE slug_name = 'bathroom-deep-descaling');

-- Carpentry SubCategories
INSERT INTO sub_category (category_id, subcategory_name, slug_name, requires_quote, base_price, created_at, updated_at, created_by, updated_by, version)
SELECT c.id, 'Door Lock & Latch Fitting', 'door-lock-fitting', false, 299.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM', 0
FROM category c WHERE c.slug_name = 'carpentry'
AND NOT EXISTS (SELECT 1 FROM sub_category WHERE slug_name = 'door-lock-fitting');

-- 3. AMC PLANS
INSERT INTO amc_plan (amc_plan_name, duration_months, price, included_visits, created_at, updated_at, created_by, updated_by, version)
SELECT 'Essential Home Care', 12, 2499.00, 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM', 0
WHERE NOT EXISTS (SELECT 1 FROM amc_plan WHERE amc_plan_name = 'Essential Home Care');

INSERT INTO amc_plan (amc_plan_name, duration_months, price, included_visits, created_at, updated_at, created_by, updated_by, version)
SELECT 'Complete Care Protection', 12, 4999.00, 8, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM', 0
WHERE NOT EXISTS (SELECT 1 FROM amc_plan WHERE amc_plan_name = 'Complete Care Protection');

INSERT INTO amc_plan (amc_plan_name, duration_months, price, included_visits, created_at, updated_at, created_by, updated_by, version)
SELECT 'Premium Villa Shield', 12, 8999.00, 12, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM', 0
WHERE NOT EXISTS (SELECT 1 FROM amc_plan WHERE amc_plan_name = 'Premium Villa Shield');

-- 4. DEFAULT USERS (Admin & Test Customer)
-- Password for both is 'Password@123'
-- BCrypt cost 12 hash: verified with BCryptPasswordEncoder(12)
INSERT INTO users (first_name, last_name, user_role, email, phone_number, password, is_active, created_at, updated_at, created_by, updated_by, version)
SELECT 'System', 'Admin', 'ADMIN', 'admin@servicehub.com', '9876543210', '$2a$12$ynX/UqXApwCi9AeRthe/NerOjSG8IqoOVUs6Q7AMzqWa8RexldggK', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM', 0
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'admin@servicehub.com' OR phone_number = '9876543210');

INSERT INTO users (first_name, last_name, user_role, email, phone_number, password, is_active, created_at, updated_at, created_by, updated_by, version)
SELECT 'Rahul', 'Sharma', 'CUSTOMER', 'rahul.sharma@example.com', '9811223344', '$2a$12$m7ayPxe1Uz9H7NVDRdMfsep3a419kqxj9Y5PmpI7cRAHiIx3PivlC', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM', 0
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'rahul.sharma@example.com' OR phone_number = '9811223344');
