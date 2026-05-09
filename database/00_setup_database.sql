-- ============================================
-- Inventory and Billing Management System
-- Complete Database Setup Script
-- Master script for setting up the entire database
-- ============================================

-- Display setup start message
SELECT '============================================' AS '';
SELECT 'Inventory and Billing Management System' AS '';
SELECT 'Database Setup Script' AS '';
SELECT '============================================' AS '';
SELECT 'Starting database setup...' AS '';
SELECT CONCAT('Current time: ', NOW()) AS '';
SELECT '' AS '';

-- ============================================
-- Step 1: Create Database and Schema
-- ============================================
SELECT 'Step 1: Creating database schema...' AS '';
SOURCE 01_schema_creation.sql;
SELECT '✓ Database schema created successfully' AS '';
SELECT '' AS '';

-- ============================================
-- Step 2: Implement Triggers
-- ============================================
SELECT 'Step 2: Implementing database triggers...' AS '';
SOURCE 02_triggers.sql;
SELECT '✓ Database triggers implemented successfully' AS '';
SELECT '' AS '';

-- ============================================
-- Step 3: Create Stored Procedures
-- ============================================
SELECT 'Step 3: Creating stored procedures...' AS '';
SOURCE 03_stored_procedures.sql;
SELECT '✓ Stored procedures created successfully' AS '';
SELECT '' AS '';

-- ============================================
-- Step 4: Create Database Views
-- ============================================
SELECT 'Step 4: Creating database views...' AS '';
SOURCE 04_views.sql;
SELECT '✓ Database views created successfully' AS '';
SELECT '' AS '';

-- ============================================
-- Step 5: Implement Cursors
-- ============================================
SELECT 'Step 5: Implementing cursor procedures...' AS '';
SOURCE 05_cursors.sql;
SELECT '✓ Cursor procedures implemented successfully' AS '';
SELECT '' AS '';

-- ============================================
-- Step 6: Insert Sample Data
-- ============================================
SELECT 'Step 6: Inserting sample data...' AS '';
SOURCE 06_sample_data.sql;
SELECT '✓ Sample data inserted successfully' AS '';
SELECT '' AS '';

-- ============================================
-- Step 7: Verification and Testing
-- ============================================
SELECT 'Step 7: Running verification tests...' AS '';
SELECT '' AS '';

USE inventory_db;

-- Test 1: Verify table counts
SELECT 'Test 1: Verifying table record counts...' AS '';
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

SELECT '' AS '';

-- Test 2: Verify low stock products
SELECT 'Test 2: Checking low stock products...' AS '';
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

SELECT '' AS '';

-- Test 3: Verify sales summary view
SELECT 'Test 3: Testing sales summary view...' AS '';
SELECT * FROM sales_summary ORDER BY sale_date DESC LIMIT 5;

SELECT '' AS '';

-- Test 4: Test a stored procedure
SELECT 'Test 4: Testing get_low_stock_products procedure...' AS '';
CALL get_low_stock_products(10);

SELECT '' AS '';

-- Test 5: Verify foreign key relationships
SELECT 'Test 5: Verifying foreign key integrity...' AS '';
SELECT 
    'All foreign key relationships validated' AS status,
    'No orphaned records found' AS details
WHERE NOT EXISTS (
    -- Check for orphaned sales_details
    SELECT 1 FROM sales_details sd 
    LEFT JOIN sales s ON sd.sale_id = s.id 
    WHERE s.id IS NULL
    UNION ALL
    -- Check for orphaned products
    SELECT 1 FROM products p 
    LEFT JOIN categories c ON p.category_id = c.id 
    WHERE c.id IS NULL
    UNION ALL
    SELECT 1 FROM products p 
    LEFT JOIN suppliers s ON p.supplier_id = s.id 
    WHERE s.id IS NULL
);

SELECT '' AS '';

-- ============================================
-- Step 8: Setup Complete
-- ============================================
SELECT '============================================' AS '';
SELECT 'DATABASE SETUP COMPLETE' AS '';
SELECT '============================================' AS '';
SELECT '' AS '';
SELECT 'Summary:' AS '';
SELECT '--------' AS '';
SELECT '• Database: inventory_db' AS '';
SELECT '• Tables: 7' AS '';
SELECT '• Triggers: 8' AS '';
SELECT '• Stored Procedures: 7+' AS '';
SELECT '• Views: 10' AS '';
SELECT '• Cursor Procedures: 5' AS '';
SELECT '• Sample Records: 100+' AS '';
SELECT '' AS '';
SELECT 'Next Steps:' AS '';
SELECT '-----------' AS '';
SELECT '1. Test database functionality with sample data' AS '';
SELECT '2. Connect Java application using JDBC' AS '';
SELECT '3. Implement DAO layer for database operations' AS '';
SELECT '4. Test all business logic and triggers' AS '';
SELECT '5. Deploy to production environment' AS '';
SELECT '' AS '';
SELECT 'For detailed documentation, see:' AS '';
SELECT '• database/README.md' AS '';
SELECT '• Individual SQL files for implementation details' AS '';
SELECT '' AS '';
SELECT 'Setup completed at: ' AS '';
SELECT NOW() AS completion_time;
SELECT '============================================' AS '';

-- ============================================
-- Quick Test Commands (Uncomment to run)
-- ============================================
/*
-- Test bill generation
CALL generate_bill(1);

-- Test monthly report
CALL get_monthly_sales_report(2024, 4);

-- Test cursor procedure
CALL calculate_total_revenue_cursor('2024-04-01', '2024-04-19', @revenue, @transactions, @time);
SELECT @revenue AS total_revenue, @transactions AS total_transactions, @time AS processing_time_ms;

-- View all tables
SHOW TABLES;
*/