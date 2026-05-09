-- ============================================
-- Inventory and Billing Management System
-- Database Views Implementation
-- Task 1.4: Implement Database Views
-- ============================================

USE inventory_db;

-- ============================================
-- View 1: sales_summary
-- Purpose: Daily sales overview with key metrics
-- ============================================
CREATE OR REPLACE VIEW sales_summary AS
SELECT 
    DATE(s.sale_date) AS sale_date,
    COUNT(DISTINCT s.id) AS total_transactions,
    COUNT(sd.id) AS total_items_sold,
    SUM(sd.quantity) AS total_quantity_sold,
    SUM(s.total_amount) AS daily_total_amount,
    AVG(s.total_amount) AS average_transaction_value,
    MAX(s.total_amount) AS largest_transaction,
    MIN(s.total_amount) AS smallest_transaction,
    GROUP_CONCAT(DISTINCT u.username ORDER BY u.username SEPARATOR ', ') AS cashiers,
    COUNT(DISTINCT u.id) AS number_of_cashiers
FROM sales s
JOIN sales_details sd ON s.id = sd.sale_id
JOIN users u ON s.user_id = u.id
GROUP BY DATE(s.sale_date)
ORDER BY DATE(s.sale_date) DESC;

-- ============================================
-- View 2: low_stock_products
-- Purpose: Inventory monitoring with stock status
-- ============================================
CREATE OR REPLACE VIEW low_stock_products AS
SELECT 
    p.id AS product_id,
    p.name AS product_name,
    p.sku,
    p.quantity AS current_quantity,
    p.reorder_level,
    p.price,
    c.name AS category_name,
    s.name AS supplier_name,
    s.contact_person AS supplier_contact,
    s.phone AS supplier_phone,
    p.updated_at AS last_stock_update,
    CASE 
        WHEN p.quantity = 0 THEN 'OUT_OF_STOCK'
        WHEN p.quantity <= p.reorder_level THEN 'LOW_STOCK'
        ELSE 'IN_STOCK'
    END AS stock_status,
    CASE 
        WHEN p.quantity = 0 THEN 0
        WHEN p.reorder_level = 0 THEN 100
        ELSE ROUND((p.quantity * 100.0 / p.reorder_level), 2)
    END AS stock_percentage,
    (p.price * p.quantity) AS stock_value,
    (p.reorder_level - p.quantity) AS units_to_reorder
FROM products p
JOIN categories c ON p.category_id = c.id
JOIN suppliers s ON p.supplier_id = s.id
WHERE p.quantity <= p.reorder_level OR p.quantity = 0
ORDER BY 
    CASE 
        WHEN p.quantity = 0 THEN 1
        WHEN p.quantity <= p.reorder_level THEN 2
        ELSE 3
    END,
    p.quantity ASC;

-- ============================================
-- View 3: daily_sales
-- Purpose: Date-based reporting with hourly breakdown
-- ============================================
CREATE OR REPLACE VIEW daily_sales AS
SELECT 
    DATE(s.sale_date) AS sale_date,
    DAYNAME(s.sale_date) AS day_name,
    HOUR(s.sale_date) AS hour_of_day,
    COUNT(DISTINCT s.id) AS transaction_count,
    COUNT(sd.id) AS item_count,
    SUM(sd.quantity) AS total_quantity_sold,
    SUM(s.total_amount) AS total_sales_amount,
    AVG(s.total_amount) AS average_transaction_amount,
    -- Payment method breakdown
    SUM(CASE WHEN s.payment_method = 'CASH' THEN s.total_amount ELSE 0 END) AS cash_sales,
    SUM(CASE WHEN s.payment_method = 'CARD' THEN s.total_amount ELSE 0 END) AS card_sales,
    SUM(CASE WHEN s.payment_method = 'ONLINE' THEN s.total_amount ELSE 0 END) AS online_sales,
    -- User activity
    COUNT(DISTINCT s.user_id) AS active_cashiers,
    GROUP_CONCAT(DISTINCT u.username ORDER BY u.username SEPARATOR ', ') AS cashier_list
FROM sales s
JOIN sales_details sd ON s.id = sd.sale_id
JOIN users u ON s.user_id = u.id
GROUP BY DATE(s.sale_date), HOUR(s.sale_date)
ORDER BY DATE(s.sale_date) DESC, HOUR(s.sale_date) ASC;

-- ============================================
-- View 4: product_performance
-- Purpose: Sales analysis by product
-- ============================================
CREATE OR REPLACE VIEW product_performance AS
SELECT 
    p.id AS product_id,
    p.name AS product_name,
    p.sku,
    c.name AS category_name,
    -- Sales statistics
    COUNT(DISTINCT sd.sale_id) AS total_sales_count,
    SUM(sd.quantity) AS total_quantity_sold,
    SUM(sd.subtotal) AS total_revenue_generated,
    AVG(sd.unit_price) AS average_sale_price,
    MIN(sd.unit_price) AS minimum_sale_price,
    MAX(sd.unit_price) AS maximum_sale_price,
    -- Inventory metrics
    p.quantity AS current_stock,
    p.reorder_level,
    (p.price * p.quantity) AS current_stock_value,
    -- Performance metrics
    ROUND(SUM(sd.quantity) / NULLIF(DATEDIFF(MAX(s.sale_date), MIN(s.sale_date)), 0), 2) AS average_daily_sales,
    ROUND(SUM(sd.subtotal) / NULLIF(COUNT(DISTINCT sd.sale_id), 0), 2) AS revenue_per_sale,
    -- Time-based metrics
    MIN(s.sale_date) AS first_sale_date,
    MAX(s.sale_date) AS last_sale_date,
    DATEDIFF(CURDATE(), MAX(s.sale_date)) AS days_since_last_sale
FROM products p
LEFT JOIN sales_details sd ON p.id = sd.product_id
LEFT JOIN sales s ON sd.sale_id = s.id
JOIN categories c ON p.category_id = c.id
GROUP BY p.id, p.name, p.sku, c.name, p.quantity, p.reorder_level, p.price
ORDER BY total_revenue_generated DESC;

-- ============================================
-- View 5: category_performance
-- Purpose: Sales analysis by category
-- ============================================
CREATE OR REPLACE VIEW category_performance AS
SELECT 
    c.id AS category_id,
    c.name AS category_name,
    COUNT(DISTINCT p.id) AS total_products,
    SUM(p.quantity) AS total_stock_quantity,
    SUM(p.price * p.quantity) AS total_stock_value,
    -- Sales metrics
    COUNT(DISTINCT sd.sale_id) AS total_sales_transactions,
    SUM(sd.quantity) AS total_quantity_sold,
    SUM(sd.subtotal) AS total_revenue,
    -- Performance ratios
    ROUND(SUM(sd.subtotal) / NULLIF(SUM(p.price * p.quantity), 0), 2) AS turnover_ratio,
    ROUND(SUM(sd.quantity) / NULLIF(SUM(p.quantity), 0), 2) AS sell_through_rate,
    -- Time analysis
    MIN(s.sale_date) AS first_sale_date,
    MAX(s.sale_date) AS last_sale_date
FROM categories c
LEFT JOIN products p ON c.id = p.category_id
LEFT JOIN sales_details sd ON p.id = sd.product_id
LEFT JOIN sales s ON sd.sale_id = s.id
GROUP BY c.id, c.name
ORDER BY total_revenue DESC;

-- ============================================
-- View 6: user_performance
-- Purpose: Cashier performance analysis
-- ============================================
CREATE OR REPLACE VIEW user_performance AS
SELECT 
    u.id AS user_id,
    u.username,
    u.role,
    u.created_at AS user_since,
    u.last_login,
    -- Sales statistics
    COUNT(DISTINCT s.id) AS total_transactions,
    SUM(s.total_amount) AS total_sales_amount,
    AVG(s.total_amount) AS average_transaction_value,
    MAX(s.total_amount) AS largest_sale,
    MIN(s.total_amount) AS smallest_sale,
    -- Item statistics
    SUM(sd.quantity) AS total_items_sold,
    COUNT(DISTINCT sd.product_id) AS unique_products_sold,
    -- Time-based metrics
    MIN(s.sale_date) AS first_sale_date,
    MAX(s.sale_date) AS last_sale_date,
    DATEDIFF(CURDATE(), MAX(s.sale_date)) AS days_since_last_sale,
    -- Performance metrics
    ROUND(SUM(s.total_amount) / NULLIF(DATEDIFF(CURDATE(), u.created_at), 0), 2) AS daily_average_sales,
    ROUND(AVG(s.total_amount), 2) AS average_sale_size
FROM users u
LEFT JOIN sales s ON u.id = s.user_id
LEFT JOIN sales_details sd ON s.id = sd.sale_id
WHERE u.role IN ('ADMIN', 'STAFF')
GROUP BY u.id, u.username, u.role, u.created_at, u.last_login
ORDER BY total_sales_amount DESC;

-- ============================================
-- View 7: supplier_performance
-- Purpose: Supplier analysis and performance tracking
-- ============================================
CREATE OR REPLACE VIEW supplier_performance AS
SELECT 
    s.id AS supplier_id,
    s.name AS supplier_name,
    s.contact_person,
    s.email,
    s.phone,
    -- Product metrics
    COUNT(DISTINCT p.id) AS total_products_supplied,
    SUM(p.quantity) AS total_current_stock,
    SUM(p.price * p.quantity) AS total_stock_value,
    -- Sales metrics
    COUNT(DISTINCT sd.sale_id) AS total_sales_involving,
    SUM(sd.quantity) AS total_quantity_sold,
    SUM(sd.subtotal) AS total_revenue_generated,
    -- Performance metrics
    ROUND(SUM(sd.subtotal) / NULLIF(SUM(p.price * p.quantity), 0), 2) AS inventory_turnover,
    ROUND(AVG(p.price), 2) AS average_product_price,
    -- Time metrics
    MIN(p.created_at) AS first_product_added,
    MAX(p.updated_at) AS last_stock_update
FROM suppliers s
LEFT JOIN products p ON s.id = p.supplier_id
LEFT JOIN sales_details sd ON p.id = sd.product_id
GROUP BY s.id, s.name, s.contact_person, s.email, s.phone
ORDER BY total_revenue_generated DESC;

-- ============================================
-- View 8: audit_summary
-- Purpose: Summary of audit logs for security monitoring
-- ============================================
CREATE OR REPLACE VIEW audit_summary AS
SELECT 
    DATE(created_at) AS audit_date,
    action_type,
    table_name,
    COUNT(*) AS event_count,
    COUNT(DISTINCT user_id) AS unique_users,
    COUNT(DISTINCT record_id) AS unique_records_affected,
    MIN(created_at) AS first_event_time,
    MAX(created_at) AS last_event_time,
    GROUP_CONCAT(DISTINCT 
        CASE 
            WHEN user_id IS NOT NULL THEN CONCAT('User:', user_id)
            ELSE 'System'
        END 
        ORDER BY user_id SEPARATOR ', '
    ) AS actors
FROM audit_log
GROUP BY DATE(created_at), action_type, table_name
ORDER BY audit_date DESC, event_count DESC;

-- ============================================
-- View 9: monthly_sales_trend
-- Purpose: Monthly sales trend analysis
-- ============================================
CREATE OR REPLACE VIEW monthly_sales_trend AS
SELECT 
    YEAR(s.sale_date) AS sale_year,
    MONTH(s.sale_date) AS sale_month,
    DATE_FORMAT(s.sale_date, '%Y-%m') AS year_month,
    DATE_FORMAT(s.sale_date, '%M %Y') AS month_name,
    -- Sales metrics
    COUNT(DISTINCT s.id) AS transaction_count,
    SUM(s.total_amount) AS total_sales_amount,
    AVG(s.total_amount) AS average_transaction_amount,
    -- Comparison metrics
    LAG(SUM(s.total_amount), 1) OVER (ORDER BY YEAR(s.sale_date), MONTH(s.sale_date)) AS previous_month_sales,
    ROUND(
        (SUM(s.total_amount) - LAG(SUM(s.total_amount), 1) OVER (ORDER BY YEAR(s.sale_date), MONTH(s.sale_date))) * 100.0 /
        NULLIF(LAG(SUM(s.total_amount), 1) OVER (ORDER BY YEAR(s.sale_date), MONTH(s.sale_date)), 0), 2
    ) AS month_over_month_growth,
    -- Cumulative metrics
    SUM(SUM(s.total_amount)) OVER (
        ORDER BY YEAR(s.sale_date), MONTH(s.sale_date) 
        ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW
    ) AS cumulative_sales,
    -- Additional metrics
    COUNT(DISTINCT s.user_id) AS active_cashiers,
    COUNT(DISTINCT sd.product_id) AS unique_products_sold
FROM sales s
JOIN sales_details sd ON s.id = sd.sale_id
GROUP BY YEAR(s.sale_date), MONTH(s.sale_date), 
         DATE_FORMAT(s.sale_date, '%Y-%m'), DATE_FORMAT(s.sale_date, '%M %Y')
ORDER BY sale_year DESC, sale_month DESC;

-- ============================================
-- View 10: real_time_inventory
-- Purpose: Real-time inventory status with alerts
-- ============================================
CREATE OR REPLACE VIEW real_time_inventory AS
SELECT 
    p.id AS product_id,
    p.name AS product_name,
    p.sku,
    c.name AS category_name,
    s.name AS supplier_name,
    -- Stock information
    p.quantity AS current_stock,
    p.reorder_level,
    p.price,
    (p.price * p.quantity) AS stock_value,
    -- Status indicators
    CASE 
        WHEN p.quantity = 0 THEN 'CRITICAL - OUT OF STOCK'
        WHEN p.quantity <= p.reorder_level THEN 'WARNING - LOW STOCK'
        WHEN p.quantity <= (p.reorder_level * 2) THEN 'NOTICE - BELOW OPTIMAL'
        ELSE 'OK - IN STOCK'
    END AS inventory_status,
    -- Sales data (last 30 days)
    COALESCE((
        SELECT SUM(sd.quantity) 
        FROM sales_details sd 
        JOIN sales s ON sd.sale_id = s.id 
        WHERE sd.product_id = p.id 
        AND s.sale_date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY)
    ), 0) AS sales_last_30_days,
    -- Days of inventory
    CASE 
        WHEN (
            SELECT SUM(sd.quantity) 
            FROM sales_details sd 
            JOIN sales s ON sd.sale_id = s.id 
            WHERE sd.product_id = p.id 
            AND s.sale_date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY)
        ) > 0 THEN 
            ROUND(p.quantity * 30.0 / NULLIF((
                SELECT SUM(sd.quantity) 
                FROM sales_details sd 
                JOIN sales s ON sd.sale_id = s.id 
                WHERE sd.product_id = p.id 
                AND s.sale_date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY)
            ), 0), 1)
        ELSE NULL
    END AS days_of_inventory,
    -- Timestamps
    p.created_at,
    p.updated_at AS last_stock_update
FROM products p
JOIN categories c ON p.category_id = c.id
JOIN suppliers s ON p.supplier_id = s.id
ORDER BY 
    CASE 
        WHEN p.quantity = 0 THEN 1
        WHEN p.quantity <= p.reorder_level THEN 2
        WHEN p.quantity <= (p.reorder_level * 2) THEN 3
        ELSE 4
    END,
    p.quantity ASC;

-- ============================================
-- Comments on Views
-- ============================================
-- sales_summary: Daily overview of sales performance
-- low_stock_products: Inventory monitoring with alerts
-- daily_sales: Hourly breakdown of daily sales
-- product_performance: Comprehensive product sales analysis
-- category_performance: Sales analysis by product category
-- user_performance: Cashier performance tracking
-- supplier_performance: Supplier analysis and evaluation
-- audit_summary: Security and audit trail summary
-- monthly_sales_trend: Monthly sales trend with growth analysis
-- real_time_inventory: Real-time inventory status with alerts

-- ============================================
-- Database Views Implementation Complete
-- ============================================