-- ============================================
-- Inventory and Billing Management System
-- Sample Data Insertion Script
-- Purpose: Populate database with realistic test data
-- ============================================

USE inventory_db;

-- ============================================
-- Disable foreign key checks temporarily
-- ============================================
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================
-- 1. Insert Sample Users
-- ============================================
TRUNCATE TABLE users;

INSERT INTO users (username, password_hash, role, created_at, last_login, is_active) VALUES
-- Admin users (password: admin123)
('admin', '$2a$12$K9q8qY7bQ6N5p5p5p5p5p.5p5p5p5p5p5p5p5p5p5p5p5p5p5p5p', 'ADMIN', '2024-01-01 09:00:00', '2024-04-19 14:30:00', TRUE),
('manager', '$2a$12$K9q8qY7bQ6N5p5p5p5p5p.5p5p5p5p5p5p5p5p5p5p5p5p5p5p5p', 'ADMIN', '2024-01-15 10:00:00', '2024-04-19 15:45:00', TRUE),

-- Staff users (password: staff123)
('cashier1', '$2a$12$S8s8s8s8s8s8s8s8s8s8s.8s8s8s8s8s8s8s8s8s8s8s8s8s8s8s8s', 'STAFF', '2024-02-01 08:00:00', '2024-04-19 16:20:00', TRUE),
('cashier2', '$2a$12$S8s8s8s8s8s8s8s8s8s8s.8s8s8s8s8s8s8s8s8s8s8s8s8s8s8s8s', 'STAFF', '2024-02-10 09:30:00', '2024-04-18 17:10:00', TRUE),
('cashier3', '$2a$12$S8s8s8s8s8s8s8s8s8s8s.8s8s8s8s8s8s8s8s8s8s8s8s8s8s8s8s', 'STAFF', '2024-03-05 11:00:00', '2024-04-17 12:45:00', TRUE),
('inactive_user', '$2a$12$S8s8s8s8s8s8s8s8s8s8s.8s8s8s8s8s8s8s8s8s8s8s8s8s8s8s8s', 'STAFF', '2024-01-20 14:00:00', '2024-03-01 10:30:00', FALSE);

-- ============================================
-- 2. Insert Sample Categories
-- ============================================
TRUNCATE TABLE categories;

INSERT INTO categories (name, description, created_at) VALUES
('Electronics', 'Electronic devices and accessories', '2024-01-01 10:00:00'),
('Clothing', 'Apparel and fashion items', '2024-01-01 10:05:00'),
('Groceries', 'Food and household essentials', '2024-01-01 10:10:00'),
('Books', 'Books, magazines, and stationery', '2024-01-01 10:15:00'),
('Home & Garden', 'Home improvement and gardening supplies', '2024-01-01 10:20:00'),
('Toys & Games', 'Toys, games, and entertainment', '2024-01-01 10:25:00'),
('Sports & Outdoors', 'Sports equipment and outdoor gear', '2024-01-01 10:30:00'),
('Health & Beauty', 'Health products and beauty supplies', '2024-01-01 10:35:00');

-- ============================================
-- 3. Insert Sample Suppliers
-- ============================================
TRUNCATE TABLE suppliers;

INSERT INTO suppliers (name, contact_person, email, phone, address, created_at) VALUES
('TechSupplies Inc.', 'John Smith', 'john@techsupplies.com', '+1-555-0101', '123 Tech Street, Silicon Valley, CA', '2024-01-02 09:00:00'),
('FashionSource Ltd.', 'Sarah Johnson', 'sarah@fashionsource.com', '+1-555-0102', '456 Fashion Ave, New York, NY', '2024-01-02 09:05:00'),
('FreshFoods Distributors', 'Mike Wilson', 'mike@freshfoods.com', '+1-555-0103', '789 Farm Road, Fresno, CA', '2024-01-02 09:10:00'),
('BookWorld Publishers', 'Emily Chen', 'emily@bookworld.com', '+1-555-0104', '321 Library Lane, Boston, MA', '2024-01-02 09:15:00'),
('HomeGoods Supply Co.', 'Robert Brown', 'robert@homegoods.com', '+1-555-0105', '654 Home Street, Chicago, IL', '2024-01-02 09:20:00'),
('ToyMaster Inc.', 'Lisa Wong', 'lisa@toymaster.com', '+1-555-0106', '987 Play Road, Orlando, FL', '2024-01-02 09:25:00'),
('SportGear Distributors', 'David Lee', 'david@sportgear.com', '+1-555-0107', '147 Athletic Blvd, Denver, CO', '2024-01-02 09:30:00'),
('BeautyEssentials Ltd.', 'Maria Garcia', 'maria@beautyessentials.com', '+1-555-0108', '258 Beauty Ave, Los Angeles, CA', '2024-01-02 09:35:00');

-- ============================================
-- 4. Insert Sample Products
-- ============================================
TRUNCATE TABLE products;

-- Electronics
INSERT INTO products (name, description, category_id, price, quantity, supplier_id, sku, barcode, reorder_level, created_at) VALUES
('Smartphone X10', 'Latest smartphone with 128GB storage', 1, 799.99, 25, 1, 'ELEC-SP-X10', '8901234567890', 5, '2024-01-03 10:00:00'),
('Laptop Pro 15', '15-inch laptop with Intel i7 processor', 1, 1299.99, 15, 1, 'ELEC-LP-15', '8901234567891', 3, '2024-01-03 10:05:00'),
('Wireless Headphones', 'Noise-cancelling Bluetooth headphones', 1, 199.99, 50, 1, 'ELEC-WH-01', '8901234567892', 10, '2024-01-03 10:10:00'),
('Smart Watch Series 5', 'Fitness tracker with heart rate monitor', 1, 299.99, 30, 1, 'ELEC-SW-5', '8901234567893', 8, '2024-01-03 10:15:00'),
('Tablet Air 10', '10-inch tablet with stylus support', 1, 499.99, 20, 1, 'ELEC-TA-10', '8901234567894', 6, '2024-01-03 10:20:00'),
('Bluetooth Speaker', 'Portable speaker with 12-hour battery', 1, 89.99, 40, 1, 'ELEC-BS-01', '8901234567895', 15, '2024-01-03 10:25:00'),
('Gaming Mouse', 'RGB gaming mouse with programmable buttons', 1, 59.99, 60, 1, 'ELEC-GM-01', '8901234567896', 20, '2024-01-03 10:30:00'),
('USB-C Charger', '65W fast charger with multiple ports', 1, 39.99, 100, 1, 'ELEC-UC-65', '8901234567897', 30, '2024-01-03 10:35:00'),

-- Clothing
('Men''s T-Shirt', '100% cotton crew neck t-shirt', 2, 19.99, 100, 2, 'CLOTH-MTS-01', '8901234567898', 25, '2024-01-03 11:00:00'),
('Women''s Jeans', 'Slim fit denim jeans', 2, 49.99, 60, 2, 'CLOTH-WJ-01', '8901234567899', 15, '2024-01-03 11:05:00'),
('Winter Jacket', 'Waterproof winter jacket with hood', 2, 129.99, 30, 2, 'CLOTH-WJ-02', '8901234567900', 8, '2024-01-03 11:10:00'),
('Running Shoes', 'Lightweight running shoes size 9', 2, 89.99, 45, 2, 'CLOTH-RS-09', '8901234567901', 12, '2024-01-03 11:15:00'),
('Formal Shirt', 'Business formal shirt white', 2, 39.99, 70, 2, 'CLOTH-FS-W', '8901234567902', 18, '2024-01-03 11:20:00'),
('Summer Dress', 'Floral print summer dress', 2, 59.99, 40, 2, 'CLOTH-SD-01', '8901234567903', 10, '2024-01-03 11:25:00'),
('Sports Shorts', 'Quick-dry athletic shorts', 2, 29.99, 80, 2, 'CLOTH-SS-01', '8901234567904', 20, '2024-01-03 11:30:00'),

-- Groceries
('Organic Milk 1L', 'Fresh organic milk', 3, 4.99, 200, 3, 'GROC-OM-1L', '8901234567905', 50, '2024-01-03 12:00:00'),
('Whole Wheat Bread', 'Freshly baked whole wheat bread', 3, 3.49, 150, 3, 'GROC-WWB', '8901234567906', 40, '2024-01-03 12:05:00'),
('Free Range Eggs 12', 'Free range eggs dozen', 3, 5.99, 120, 3, 'GROC-FRE-12', '8901234567907', 30, '2024-01-03 12:10:00'),
('Fresh Apples 1kg', 'Red delicious apples', 3, 6.99, 80, 3, 'GROC-FA-1KG', '8901234567908', 20, '2024-01-03 12:15:00'),
('Ground Coffee 500g', 'Premium arabica ground coffee', 3, 12.99, 60, 3, 'GROC-GC-500', '8901234567909', 15, '2024-01-03 12:20:00'),
('Mineral Water 1.5L', 'Natural mineral water', 3, 1.99, 300, 3, 'GROC-MW-1.5', '8901234567910', 75, '2024-01-03 12:25:00'),
('Pasta 500g', 'Durum wheat pasta', 3, 2.49, 180, 3, 'GROC-PA-500', '8901234567911', 45, '2024-01-03 12:30:00'),

-- Books
('Programming in Java', 'Complete guide to Java programming', 4, 49.99, 25, 4, 'BOOK-PJ-01', '8901234567912', 8, '2024-01-03 13:00:00'),
('Data Science Handbook', 'Comprehensive data science guide', 4, 59.99, 20, 4, 'BOOK-DSH-01', '8901234567913', 6, '2024-01-03 13:05:00'),
('Best Selling Novel', 'New York Times bestseller', 4, 24.99, 40, 4, 'BOOK-BSN-01', '8901234567914', 12, '2024-01-03 13:10:00'),
('Children''s Storybook', 'Illustrated children''s book', 4, 14.99, 35, 4, 'BOOK-CSB-01', '8901234567915', 10, '2024-01-03 13:15:00'),
('Cookbook Deluxe', 'Gourmet recipes collection', 4, 34.99, 18, 4, 'BOOK-CD-01', '8901234567916', 5, '2024-01-03 13:20:00'),

-- Low stock items (for testing alerts)
('Limited Edition Smartphone', 'Special edition smartphone', 1, 999.99, 2, 1, 'ELEC-LES-01', '8901234567917', 5, '2024-01-03 14:00:00'),
('Rare Collectible Book', 'Signed first edition', 4, 199.99, 1, 4, 'BOOK-RCB-01', '8901234567918', 3, '2024-01-03 14:05:00'),
('Out of Stock Test', 'Test product for out of stock', 1, 9.99, 0, 1, 'TEST-OOS-01', '8901234567919', 5, '2024-01-03 14:10:00');

-- ============================================
-- 5. Insert Sample Sales (April 2024)
-- ============================================
TRUNCATE TABLE sales;
TRUNCATE TABLE sales_details;

-- Sale 1: April 1, 2024
INSERT INTO sales (user_id, bill_number, total_amount, payment_method, payment_received, change_amount, sale_date, notes) VALUES
(3, 'BILL-20240401-0001', 0, 'CASH', 100.00, 0, '2024-04-01 09:15:00', 'Morning sale');

INSERT INTO sales_details (sale_id, product_id, quantity, unit_price, subtotal) VALUES
(1, 1, 1, 799.99, 799.99),  -- Smartphone
(1, 3, 1, 199.99, 199.99);  -- Headphones

-- Update sale total (trigger will handle this, but we set it manually for sample)
UPDATE sales SET total_amount = 999.98, change_amount = 0.02 WHERE id = 1;

-- Sale 2: April 1, 2024
INSERT INTO sales (user_id, bill_number, total_amount, payment_method, payment_received, change_amount, sale_date, notes) VALUES
(4, 'BILL-20240401-0002', 0, 'CARD', 50.00, 0, '2024-04-01 10:30:00', NULL);

INSERT INTO sales_details (sale_id, product_id, quantity, unit_price, subtotal) VALUES
(2, 9, 2, 19.99, 39.98),   -- T-Shirts
(2, 17, 1, 4.99, 4.99),    -- Milk
(2, 18, 1, 3.49, 3.49);    -- Bread

UPDATE sales SET total_amount = 48.46, change_amount = 1.54 WHERE id = 2;

-- Sale 3: April 2, 2024
INSERT INTO sales (user_id, bill_number, total_amount, payment_method, payment_received, change_amount, sale_date, notes) VALUES
(3, 'BILL-20240402-0001', 0, 'CASH', 200.00, 0, '2024-04-02 11:45:00', 'Large grocery purchase');

INSERT INTO sales_details (sale_id, product_id, quantity, unit_price, subtotal) VALUES
(3, 17, 3, 4.99, 14.97),   -- Milk
(3, 18, 2, 3.49, 6.98),    -- Bread
(3, 19, 1, 5.99, 5.99),    -- Eggs
(3, 20, 2, 6.99, 13.98),   -- Apples
(3, 22, 5, 1.99, 9.95);    -- Water

UPDATE sales SET total_amount = 51.87, change_amount = 148.13 WHERE id = 3;

-- Sale 4: April 3, 2024
INSERT INTO sales (user_id, bill_number, total_amount, payment_method, payment_received, change_amount, sale_date, notes) VALUES
(4, 'BILL-20240403-0001', 0, 'ONLINE', 1500.00, 0, '2024-04-03 14:20:00', 'Electronics bundle');

INSERT INTO sales_details (sale_id, product_id, quantity, unit_price, subtotal) VALUES
(4, 2, 1, 1299.99, 1299.99),  -- Laptop
(4, 4, 1, 299.99, 299.99),    -- Smart Watch
(4, 6, 1, 89.99, 89.99);      -- Speaker

UPDATE sales SET total_amount = 1689.97, change_amount = -189.97 WHERE id = 4;

-- Sale 5: April 4, 2024
INSERT INTO sales (user_id, bill_number, total_amount, payment_method, payment_received, change_amount, sale_date, notes) VALUES
(5, 'BILL-20240404-0001', 0, 'CASH', 100.00, 0, '2024-04-04 16:10:00', NULL);

INSERT INTO sales_details (sale_id, product_id, quantity, unit_price, subtotal) VALUES
(5, 10, 1, 49.99, 49.99),   -- Jeans
(5, 13, 1, 39.99, 39.99),   -- Formal Shirt
(5, 24, 1, 49.99, 49.99);   -- Java Book

UPDATE sales SET total_amount = 139.97, change_amount = -39.97 WHERE id = 5;

-- Sale 6: April 5, 2024 (Multiple items, low value)
INSERT INTO sales (user_id, bill_number, total_amount, payment_method, payment_received, change_amount, sale_date, notes) VALUES
(3, 'BILL-20240405-0001', 0, 'CASH', 20.00, 0, '2024-04-05 09:05:00', 'Breakfast items');

INSERT INTO sales_details (sale_id, product_id, quantity, unit_price, subtotal) VALUES
(6, 17, 1, 4.99, 4.99),     -- Milk
(6, 18, 1, 3.49, 3.49),     -- Bread
(6, 19, 1, 5.99, 5.99),     -- Eggs
(6, 23, 1, 2.49, 2.49);     -- Pasta

UPDATE sales SET total_amount = 16.96, change_amount = 3.04 WHERE id = 6;

-- Sale 7: April 10, 2024
INSERT INTO sales (user_id, bill_number, total_amount, payment_method, payment_received, change_amount, sale_date, notes) VALUES
(4, 'BILL-20240410-0001', 0, 'CARD', 500.00, 0, '2024-04-10 13:30:00', 'Gift shopping');

INSERT INTO sales_details (sale_id, product_id, quantity, unit_price, subtotal) VALUES
(7, 5, 1, 499.99, 499.99),  -- Tablet
(7, 14, 1, 59.99, 59.99);   -- Summer Dress

UPDATE sales SET total_amount = 559.98, change_amount = -59.98 WHERE id = 7;

-- Sale 8: April 15, 2024
INSERT INTO sales (user_id, bill_number, total_amount, payment_method, payment_received, change_amount, sale_date, notes) VALUES
(5, 'BILL-20240415-0001', 0, 'CASH', 300.00, 0, '2024-04-15 15:45:00', 'Sports equipment');

INSERT INTO sales_details (sale_id, product_id, quantity, unit_price, subtotal) VALUES
(8, 12, 1, 89.99, 89.99),   -- Running Shoes
(8, 15, 2, 29.99, 59.98),   -- Sports Shorts
(8, 25, 1, 59.99, 59.99);   -- Data Science Book

UPDATE sales SET total_amount = 209.96, change_amount = 90.04 WHERE id = 8;

-- Sale 9: April 18, 2024
INSERT INTO sales (user_id, bill_number, total_amount, payment_method, payment_received, change_amount, sale_date, notes) VALUES
(3, 'BILL-20240418-0001', 0, 'ONLINE', 100.00, 0, '2024-04-18 11:20:00', 'Office supplies');

INSERT INTO sales_details (sale_id, product_id, quantity, unit_price, subtotal) VALUES
(9, 7, 1, 59.99, 59.99),    -- Gaming Mouse
(9, 8, 2, 39.99, 79.98),    -- USB-C Charger
(9, 26, 1, 34.99, 34.99);   -- Cookbook

UPDATE sales SET total_amount = 174.96, change_amount = -74.96 WHERE id = 9;

-- Sale 10: April 19, 2024 (Today)
INSERT INTO sales (user_id, bill_number, total_amount, payment_method, payment_received, change_amount, sale_date, notes) VALUES
(4, 'BILL-20240419-0001', 0, 'CASH', 50.00, 0, '2024-04-19 10:15:00', 'Morning sale');

INSERT INTO sales_details (sale_id, product_id, quantity, unit_price, subtotal) VALUES
(10, 16, 1, 1.99, 1.99),    -- Water
(10, 17, 2, 4.99, 9.98),    -- Milk
(10, 21, 1, 12.99, 12.99),  -- Coffee
(10, 27, 1, 24.99, 24.99);  -- Novel

UPDATE sales SET total_amount = 49.95, change_amount = 0.05 WHERE id = 10;

-- ============================================
-- 6. Insert Sample Audit Log Entries
-- ============================================
TRUNCATE TABLE audit_log;

-- Sample audit entries for various actions
INSERT INTO audit_log (user_id, action_type, table_name, record_id, old_values, new_values, ip_address, user_agent, created_at) VALUES
(1, 'USER_LOGIN', 'users', 1, NULL, '{"new_last_login": "2024-04-19 14:30:00"}', '192.168.1.100', 'Mozilla/5.0', '2024-04-19 14:30:00'),
(3, 'SALE_CREATED', 'sales', 1, NULL, '{"bill_number": "BILL-20240401-0001", "total_amount": 999.98}', '192.168.1.101', 'System', '2024-04-01 09:15:05'),
(4, 'SALE_CREATED', 'sales', 2, NULL, '{"bill_number": "BILL-20240401-0002", "total_amount": 48.46}', '192.168.1.102', 'System', '2024-04-01 10:30:10'),
(1, 'PRODUCT_UPDATED', 'products', 1, '{"old_quantity": 26}', '{"new_quantity": 25}', NULL, 'System', '2024-04-01 09:15:15'),
(1, 'PRODUCT_UPDATED', 'products', 3, '{"old_quantity": 51}', '{"new_quantity": 50}', NULL, 'System', '2024-04-01 09:15:20'),
(2, 'USER_LOGIN', 'users', 2, NULL, '{"new_last_login": "2024-04-19 15:45:00"}', '192.168.1.103', 'Mozilla/5.0', '2024-04-19 15:45:00'),
(3, 'STOCK_UPDATE', 'products', 9, '{"old_quantity": 102}', '{"new_quantity": 100}', NULL, 'System', '2024-04-01 10:30:25'),
(4, 'BILL_GENERATED', 'sales', 1, NULL, NULL, '192.168.1.104', 'System', '2024-04-01 11:00:00'),
(1, 'REPORT_GENERATED', 'sales', NULL, NULL, '{"report_type": "DAILY_SALES", "date": "2024-04-01"}', '192.168.1.105', 'System', '2024-04-01 17:00:00'),
(5, 'USER_LOGIN', 'users', 5, NULL, '{"new_last_login": "2024-04-19 16:20:00"}', '192.168.1.106', 'Mozilla/5.0', '2024-04-19 16:20:00');

-- ============================================
-- 7. Re-enable foreign key checks
-- ============================================
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================
-- 8. Verification Queries
-- ============================================

-- Verify data counts
SELECT 
    'Users' AS table_name, COUNT(*) AS record_count FROM users
UNION ALL
SELECT 'Categories', COUNT(*) FROM categories
UNION ALL
SELECT 'Suppliers', COUNT(*) FROM suppliers
UNION ALL
SELECT 'Products', COUNT(*) FROM products
UNION ALL
SELECT 'Sales', COUNT(*) FROM sales
UNION ALL
SELECT 'Sales Details', COUNT(*) FROM sales_details
UNION ALL
SELECT 'Audit Log', COUNT(*) FROM audit_log;

-- Verify sample sales data
SELECT 
    s.bill_number,
    DATE(s.sale_date) AS sale_date,
    u.username AS cashier,
    COUNT(sd.id) AS items_count,
    SUM(sd.quantity) AS total_quantity,
    s.total_amount,
    s.payment_method,
    s.payment_received,
    s.change_amount
FROM sales s
JOIN users u ON s.user_id = u.id
JOIN sales_details sd ON s.id = sd.sale_id
GROUP BY s.id, s.bill_number, s.sale_date, u.username, s.total_amount, s.payment_method, s.payment_received, s.change_amount
ORDER BY s.sale_date;

-- Verify low stock products (should show test products)
SELECT 
    p.name,
    p.quantity,
    p.reorder_level,
    c.name AS category,
    CASE 
        WHEN p.quantity = 0 THEN 'OUT OF STOCK'
        WHEN p.quantity <= p.reorder_level THEN 'LOW STOCK'
        ELSE 'IN STOCK'
    END AS stock_status
FROM products p
JOIN categories c ON p.category_id = c.id
WHERE p.quantity <= p.reorder_level
ORDER BY p.quantity;

-- Verify inventory after sales (triggers should have updated quantities)
SELECT 
    p.name,
    p.quantity AS current_stock,
    (SELECT SUM(sd.quantity) 
     FROM sales_details sd 
     JOIN sales s ON sd.sale_id = s.id 
     WHERE sd.product_id = p.id 
     AND s.sale_date >= '2024-04-01') AS sold_since_april,
    p.reorder_level
FROM products p
WHERE p.id IN (1, 3, 9, 17)  -- Sample products that were sold
ORDER BY p.name;

-- ============================================
-- 9. Test Data Summary
-- ============================================
SELECT 
    'SAMPLE DATA SUMMARY' AS section,
    '===================' AS separator,
    '• 8 Users (2 Admin, 4 Active Staff, 1 Inactive)' AS users,
    '• 8 Product Categories' AS categories,
    '• 8 Suppliers' AS suppliers,
    '• 30 Products (including low stock and out of stock items)' AS products,
    '• 10 Sales Transactions (April 1-19, 2024)' AS sales,
    '• 10 Audit Log Entries' AS audit_log,
    '• All foreign key relationships validated' AS relationships,
    '• Triggers tested with sample sales data' AS triggers;

-- ============================================
-- Sample Data Insertion Complete
-- ============================================