SET search_path TO servicehub;

-- ============================================================
-- CATEGORY
-- ============================================================

INSERT INTO category
(
    category_name,
    slug_name,
    created_at,
    updated_at,
    created_by,
    updated_by,
    version
)
VALUES
    (
        'Laptop Repair',
        'laptop-repair',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        'SYSTEM',
        'SYSTEM',
        0
    ),
    (
        'CCTV Installation',
        'cctv-installation',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        'SYSTEM',
        'SYSTEM',
        0
    ),
    (
        'AMC',
        'amc',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        'SYSTEM',
        'SYSTEM',
        0
    );


-- ============================================================
-- SUB CATEGORIES
-- ============================================================

INSERT INTO sub_category
(
    category_id,
    subcategory_name,
    slug_name,
    requires_quote,
    base_price,
    created_at,
    updated_at,
    created_by,
    updated_by,
    version
)
SELECT
    id,
    'Laptop Screen Replacement',
    'laptop-screen-replacement',
    TRUE,
    NULL,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'SYSTEM',
    'SYSTEM',
    0
FROM category
WHERE slug_name = 'laptop-repair';


INSERT INTO sub_category
(
    category_id,
    subcategory_name,
    slug_name,
    requires_quote,
    base_price,
    created_at,
    updated_at,
    created_by,
    updated_by,
    version
)
SELECT
    id,
    'Laptop Keyboard Replacement',
    'laptop-keyboard-replacement',
    TRUE,
    NULL,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'SYSTEM',
    'SYSTEM',
    0
FROM category
WHERE slug_name = 'laptop-repair';


-- ============================================================
-- AMC PLANS
-- ============================================================

INSERT INTO amc_plan
(
    amc_plan_name,
    duration_months,
    price,
    included_visits,
    created_at,
    updated_at,
    created_by,
    updated_by,
    version
)
VALUES
    (
        'Basic Laptop AMC',
        12,
        2999.00,
        3,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        'SYSTEM',
        'SYSTEM',
        0
    ),
    (
        'Premium Laptop AMC',
        12,
        4999.00,
        6,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        'SYSTEM',
        'SYSTEM',
        0
    );