-- ============================================
-- Inventory and Billing Management System
-- Stored Procedures Implementation
-- Task 1.3: Implement Stored Procedures
-- ============================================

USE inventory_db;

-- ============================================
-- Procedure 1: add_product
-- Purpose: Add new product with comprehensive validation
-- Parameters: 
--   p_name, p_description, p_category_id, p_price, p_quantity, p_supplier_id, p_sku, p_barcode, p_reorder_level
-- ============================================
DELIMITER $$

CREATE PROCEDURE add_product(
    IN p_name VARCHAR(200),
    IN p_description TEXT,
    IN p_category_id INT,
    IN p_price DECIMAL(10,2),
    IN p_quantity INT,
    IN p_supplier_id INT,
    IN p_sku VARCHAR(50),
    IN p_barcode VARCHAR(100),
    IN p_reorder_level INT
)
BEGIN
    DECLARE v_category_exists INT;
    DECLARE v_supplier_exists INT;
    DECLARE v_sku_exists INT;
    DECLARE v_product_id INT;
    
    -- Start transaction
    START TRANSACTION;
    
    -- Validate category exists
    SELECT COUNT(*) INTO v_category_exists 
    FROM categories 
    WHERE id = p_category_id;
    
    IF v_category_exists = 0 THEN
        ROLLBACK;
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Category does not exist';
    END IF;
    
    -- Validate supplier exists
    SELECT COUNT(*) INTO v_supplier_exists 
    FROM suppliers 
    WHERE id = p_supplier_id;
    
    IF v_supplier_exists = 0 THEN
        ROLLBACK;
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Supplier does not exist';
    END IF;
    
    -- Validate SKU uniqueness (if provided)
    IF p_sku IS NOT NULL AND p_sku != '' THEN
        SELECT COUNT(*) INTO v_sku_exists 
        FROM products 
        WHERE sku = p_sku;
        
        IF v_sku_exists > 0 THEN
            ROLLBACK;
            SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = CONCAT('SKU "', p_sku, '" already exists');
        END IF;
    END IF;
    
    -- Validate price
    IF p_price <= 0 THEN
        ROLLBACK;
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Price must be greater than 0';
    END IF;
    
    -- Validate quantity
    IF p_quantity < 0 THEN
        ROLLBACK;
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Quantity cannot be negative';
    END IF;
    
    -- Validate reorder level
    IF p_reorder_level < 0 THEN
        ROLLBACK;
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Reorder level cannot be negative';
    END IF;
    
    -- Insert the product
    INSERT INTO products (
        name, description, category_id, price, quantity, 
        supplier_id, sku, barcode, reorder_level
    ) VALUES (
        p_name, p_description, p_category_id, p_price, p_quantity,
        p_supplier_id, p_sku, p_barcode, p_reorder_level
    );
    
    -- Get the inserted product ID
    SET v_product_id = LAST_INSERT_ID();
    
    -- Log the action
    INSERT INTO audit_log (
        action_type, table_name, record_id, new_values
    ) VALUES (
        'PRODUCT_CREATED', 'products', v_product_id,
        JSON_OBJECT(
            'name', p_name,
            'category_id', p_category_id,
            'price', p_price,
            'quantity', p_quantity,
            'supplier_id', p_supplier_id
        )
    );
    
    -- Commit transaction
    COMMIT;
    
    -- Return success message and product ID
    SELECT 
        'Product added successfully' AS message,
        v_product_id AS product_id,
        p_name AS product_name;
END$$

DELIMITER ;

-- ============================================
-- Procedure 2: generate_bill
-- Purpose: Generate complete bill for a sale
-- Parameters: p_sale_id
-- Returns: Bill details including items, totals, and payment information
-- ============================================
DELIMITER $$

CREATE PROCEDURE generate_bill(IN p_sale_id INT)
BEGIN
    DECLARE v_sale_exists INT;
    DECLARE v_bill_number VARCHAR(50);
    DECLARE v_sale_date DATETIME;
    DECLARE v_total_amount DECIMAL(10,2);
    DECLARE v_payment_method VARCHAR(20);
    DECLARE v_payment_received DECIMAL(10,2);
    DECLARE v_change_amount DECIMAL(10,2);
    DECLARE v_user_id INT;
    DECLARE v_username VARCHAR(50);
    
    -- Check if sale exists
    SELECT COUNT(*) INTO v_sale_exists 
    FROM sales 
    WHERE id = p_sale_id;
    
    IF v_sale_exists = 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Sale does not exist';
    END IF;
    
    -- Get sale information
    SELECT 
        s.bill_number, s.sale_date, s.total_amount, 
        s.payment_method, s.payment_received, s.change_amount,
        s.user_id, u.username
    INTO 
        v_bill_number, v_sale_date, v_total_amount,
        v_payment_method, v_payment_received, v_change_amount,
        v_user_id, v_username
    FROM sales s
    JOIN users u ON s.user_id = u.id
    WHERE s.id = p_sale_id;
    
    -- Return bill header
    SELECT 
        v_bill_number AS bill_number,
        v_sale_date AS sale_date,
        v_username AS cashier,
        v_total_amount AS total_amount,
        v_payment_method AS payment_method,
        v_payment_received AS payment_received,
        v_change_amount AS change_amount;
    
    -- Return bill items
    SELECT 
        ROW_NUMBER() OVER (ORDER BY sd.id) AS item_no,
        p.name AS product_name,
        sd.quantity,
        sd.unit_price,
        sd.subtotal
    FROM sales_details sd
    JOIN products p ON sd.product_id = p.id
    WHERE sd.sale_id = p_sale_id
    ORDER BY sd.id;
    
    -- Return bill summary
    SELECT 
        COUNT(*) AS total_items,
        SUM(sd.quantity) AS total_quantity,
        SUM(sd.subtotal) AS items_total,
        v_total_amount AS grand_total,
        v_payment_received AS amount_paid,
        v_change_amount AS change_due
    FROM sales_details sd
    WHERE sd.sale_id = p_sale_id;
    
    -- Log bill generation
    INSERT INTO audit_log (
        user_id, action_type, table_name, record_id
    ) VALUES (
        v_user_id, 'BILL_GENERATED', 'sales', p_sale_id
    );
END$$

DELIMITER ;

-- ============================================
-- Procedure 3: get_low_stock_products
-- Purpose: Get products with quantity below specified threshold
-- Parameters: p_threshold (optional, defaults to reorder_level)
-- ============================================
DELIMITER $$

CREATE PROCEDURE get_low_stock_products(IN p_threshold INT)
BEGIN
    -- If threshold not provided, use product's reorder_level
    IF p_threshold IS NULL OR p_threshold <= 0 THEN
        SELECT 
            p.id,
            p.name,
            p.quantity,
            p.reorder_level,
            p.price,
            c.name AS category_name,
            s.name AS supplier_name,
            CASE 
                WHEN p.quantity = 0 THEN 'OUT_OF_STOCK'
                WHEN p.quantity <= p.reorder_level THEN 'LOW_STOCK'
                ELSE 'IN_STOCK'
            END AS stock_status,
            ROUND((p.quantity / p.reorder_level) * 100, 2) AS stock_percentage
        FROM products p
        JOIN categories c ON p.category_id = c.id
        JOIN suppliers s ON p.supplier_id = s.id
        WHERE p.quantity <= p.reorder_level
        ORDER BY p.quantity ASC, p.name ASC;
    ELSE
        -- Use provided threshold
        SELECT 
            p.id,
            p.name,
            p.quantity,
            p_threshold AS threshold,
            p.price,
            c.name AS category_name,
            s.name AS supplier_name,
            CASE 
                WHEN p.quantity = 0 THEN 'OUT_OF_STOCK'
                WHEN p.quantity <= p_threshold THEN 'LOW_STOCK'
                ELSE 'IN_STOCK'
            END AS stock_status,
            ROUND((p.quantity / p_threshold) * 100, 2) AS stock_percentage
        FROM products p
        JOIN categories c ON p.category_id = c.id
        JOIN suppliers s ON p.supplier_id = s.id
        WHERE p.quantity <= p_threshold
        ORDER BY p.quantity ASC, p.name ASC;
    END IF;
    
    -- Return summary statistics
    SELECT 
        COUNT(*) AS total_low_stock_items,
        SUM(p.quantity) AS total_remaining_quantity,
        SUM(p.price * p.quantity) AS total_stock_value,
        AVG(p.quantity) AS average_quantity
    FROM products p
    WHERE p.quantity <= COALESCE(p_threshold, p.reorder_level);
END$$

DELIMITER ;

-- ============================================
-- Procedure 4: get_monthly_sales_report
-- Purpose: Generate comprehensive monthly sales report
-- Parameters: p_year, p_month
-- ============================================
DELIMITER $$

CREATE PROCEDURE get_monthly_sales_report(
    IN p_year INT,
    IN p_month INT
)
BEGIN
    DECLARE v_start_date DATE;
    DECLARE v_end_date DATE;
    DECLARE v_days_in_month INT;
    
    -- Validate parameters
    IF p_year IS NULL OR p_year < 2000 OR p_year > 2100 THEN
        SET p_year = YEAR(CURRENT_DATE);
    END IF;
    
    IF p_month IS NULL OR p_month < 1 OR p_month > 12 THEN
        SET p_month = MONTH(CURRENT_DATE);
    END IF;
    
    -- Calculate date range
    SET v_start_date = DATE(CONCAT(p_year, '-', LPAD(p_month, 2, '0'), '-01'));
    SET v_end_date = LAST_DAY(v_start_date);
    SET v_days_in_month = DAY(v_end_date);
    
    -- Return report header
    SELECT 
        CONCAT(MONTHNAME(v_start_date), ' ', p_year) AS report_period,
        v_start_date AS start_date,
        v_end_date AS end_date,
        v_days_in_month AS days_in_month;
    
    -- Daily sales summary
    SELECT 
        DATE(s.sale_date) AS sale_date,
        COUNT(DISTINCT s.id) AS total_transactions,
        COUNT(sd.id) AS total_items_sold,
        SUM(sd.quantity) AS total_quantity_sold,
        SUM(s.total_amount) AS daily_total,
        AVG(s.total_amount) AS average_transaction_value
    FROM sales s
    JOIN sales_details sd ON s.id = sd.sale_id
    WHERE DATE(s.sale_date) BETWEEN v_start_date AND v_end_date
    GROUP BY DATE(s.sale_date)
    ORDER BY DATE(s.sale_date);
    
    -- Product performance
    SELECT 
        p.id,
        p.name,
        c.name AS category,
        SUM(sd.quantity) AS total_quantity_sold,
        SUM(sd.subtotal) AS total_revenue,
        AVG(sd.unit_price) AS average_sale_price,
        ROUND(SUM(sd.quantity) / v_days_in_month, 2) AS daily_average_sales
    FROM sales_details sd
    JOIN products p ON sd.product_id = p.id
    JOIN categories c ON p.category_id = c.id
    JOIN sales s ON sd.sale_id = s.id
    WHERE DATE(s.sale_date) BETWEEN v_start_date AND v_end_date
    GROUP BY p.id, p.name, c.name
    ORDER BY total_revenue DESC
    LIMIT 20;
    
    -- Category performance
    SELECT 
        c.id,
        c.name AS category_name,
        COUNT(DISTINCT p.id) AS unique_products_sold,
        SUM(sd.quantity) AS total_quantity_sold,
        SUM(sd.subtotal) AS total_revenue,
        ROUND(SUM(sd.subtotal) / v_days_in_month, 2) AS daily_average_revenue
    FROM sales_details sd
    JOIN products p ON sd.product_id = p.id
    JOIN categories c ON p.category_id = c.id
    JOIN sales s ON sd.sale_id = s.id
    WHERE DATE(s.sale_date) BETWEEN v_start_date AND v_end_date
    GROUP BY c.id, c.name
    ORDER BY total_revenue DESC;
    
    -- User performance (cashiers)
    SELECT 
        u.id,
        u.username,
        u.role,
        COUNT(DISTINCT s.id) AS transactions_processed,
        SUM(s.total_amount) AS total_sales_amount,
        AVG(s.total_amount) AS average_sale_amount,
        MAX(s.total_amount) AS largest_sale,
        MIN(s.total_amount) AS smallest_sale
    FROM sales s
    JOIN users u ON s.user_id = u.id
    WHERE DATE(s.sale_date) BETWEEN v_start_date AND v_end_date
    GROUP BY u.id, u.username, u.role
    ORDER BY total_sales_amount DESC;
    
    -- Payment method analysis
    SELECT 
        s.payment_method,
        COUNT(*) AS transaction_count,
        SUM(s.total_amount) AS total_amount,
        ROUND(AVG(s.total_amount), 2) AS average_amount,
        ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM sales 
                                  WHERE DATE(sale_date) BETWEEN v_start_date AND v_end_date), 2) AS percentage
    FROM sales s
    WHERE DATE(s.sale_date) BETWEEN v_start_date AND v_end_date
    GROUP BY s.payment_method
    ORDER BY total_amount DESC;
    
    -- Hourly sales pattern
    SELECT 
        HOUR(s.sale_date) AS hour_of_day,
        COUNT(*) AS transaction_count,
        SUM(s.total_amount) AS total_amount,
        AVG(s.total_amount) AS average_amount
    FROM sales s
    WHERE DATE(s.sale_date) BETWEEN v_start_date AND v_end_date
    GROUP BY HOUR(s.sale_date)
    ORDER BY hour_of_day;
    
    -- Monthly summary statistics
    SELECT 
        'Monthly Summary' AS metric,
        COUNT(DISTINCT s.id) AS total_transactions,
        COUNT(sd.id) AS total_items_sold,
        SUM(sd.quantity) AS total_quantity_sold,
        SUM(s.total_amount) AS total_revenue,
        ROUND(SUM(s.total_amount) / v_days_in_month, 2) AS daily_average_revenue,
        ROUND(AVG(s.total_amount), 2) AS average_transaction_value,
        MAX(s.total_amount) AS largest_transaction,
        MIN(s.total_amount) AS smallest_transaction
    FROM sales s
    JOIN sales_details sd ON s.id = sd.sale_id
    WHERE DATE(s.sale_date) BETWEEN v_start_date AND v_end_date;
    
    -- Log report generation
    INSERT INTO audit_log (
        action_type, table_name, new_values
    ) VALUES (
        'REPORT_GENERATED', 'sales',
        JSON_OBJECT(
            'report_type', 'MONTHLY_SALES',
            'year', p_year,
            'month', p_month,
            'generated_at', NOW()
        )
    );
END$$

DELIMITER ;

-- ============================================
-- Additional Utility Procedures
-- ============================================

-- Procedure: process_sale
-- Purpose: Complete sale transaction with all validations
DELIMITER $$

CREATE PROCEDURE process_sale(
    IN p_user_id INT,
    IN p_payment_method VARCHAR(20),
    IN p_payment_received DECIMAL(10,2),
    OUT p_sale_id INT,
    OUT p_bill_number VARCHAR(50)
)
BEGIN
    DECLARE v_sale_date DATETIME DEFAULT NOW();
    DECLARE v_bill_counter INT;
    
    -- Generate bill number
    SELECT COUNT(*) + 1 INTO v_bill_counter
    FROM sales 
    WHERE DATE(sale_date) = DATE(v_sale_date);
    
    SET p_bill_number = CONCAT('BILL-', DATE_FORMAT(v_sale_date, '%Y%m%d'), '-', 
                              LPAD(v_bill_counter, 4, '0'));
    
    -- Create sale record (triggers will handle validation)
    INSERT INTO sales (
        user_id, bill_number, total_amount, 
        payment_method, payment_received, sale_date
    ) VALUES (
        p_user_id, p_bill_number, 0, -- total_amount will be updated by trigger
        p_payment_method, p_payment_received, v_sale_date
    );
    
    SET p_sale_id = LAST_INSERT_ID();
    
    SELECT 
        'Sale created successfully' AS message,
        p_sale_id AS sale_id,
        p_bill_number AS bill_number;
END$$

DELIMITER ;

-- Procedure: add_sale_item
-- Purpose: Add item to existing sale
DELIMITER $$

CREATE PROCEDURE add_sale_item(
    IN p_sale_id INT,
    IN p_product_id INT,
    IN p_quantity INT,
    IN p_unit_price DECIMAL(10,2)
)
BEGIN
    DECLARE v_subtotal DECIMAL(10,2);
    
    -- Calculate subtotal
    SET v_subtotal = p_quantity * p_unit_price;
    
    -- Insert sale detail (triggers will handle stock validation)
    INSERT INTO sales_details (
        sale_id, product_id, quantity, unit_price, subtotal
    ) VALUES (
        p_sale_id, p_product_id, p_quantity, p_unit_price, v_subtotal
    );
    
    SELECT 
        'Item added to sale successfully' AS message,
        LAST_INSERT_ID() AS sale_detail_id,
        v_subtotal AS item_subtotal;
END$$

DELIMITER ;

-- Procedure: get_product_statistics
-- Purpose: Get comprehensive statistics for a product
DELIMITER $$

CREATE PROCEDURE get_product_statistics(IN p_product_id INT)
BEGIN
    -- Product basic info
    SELECT 
        p.*,
        c.name AS category_name,
        s.name AS supplier_name
    FROM products p
    JOIN categories c ON p.category_id = c.id
    JOIN suppliers s ON p.supplier_id = s.id
    WHERE p.id = p_product_id;
    
    -- Sales statistics
    SELECT 
        COUNT(*) AS total_sales,
        SUM(sd.quantity) AS total_quantity_sold,
        SUM(sd.subtotal) AS total_revenue,
        AVG(sd.unit_price) AS average_sale_price,
        MIN(sd.unit_price) AS minimum_sale_price,
        MAX(sd.unit_price) AS maximum_sale_price
    FROM sales_details sd
    WHERE sd.product_id = p_product_id;
    
    -- Monthly sales trend (last 6 months)
    SELECT 
        DATE_FORMAT(s.sale_date, '%Y-%m') AS month,
        SUM(sd.quantity) AS quantity_sold,
        SUM(sd.subtotal) AS revenue
    FROM sales_details sd
    JOIN sales s ON sd.sale_id = s.id
    WHERE sd.product_id = p_product_id
        AND s.sale_date >= DATE_SUB(NOW(), INTERVAL 6 MONTH)
    GROUP BY DATE_FORMAT(s.sale_date, '%Y-%m')
    ORDER BY month DESC;
    
    -- Daily sales (last 30 days)
    SELECT 
        DATE(s.sale_date) AS sale_date,
        SUM(sd.quantity) AS daily_quantity_sold,
        SUM(sd.subtotal) AS daily_revenue
    FROM sales_details sd
    JOIN sales s ON sd.sale_id = s.id
    WHERE sd.product_id = p_product_id
        AND s.sale_date >= DATE_SUB(NOW(), INTERVAL 30 DAY)
    GROUP BY DATE(s.sale_date)
    ORDER BY sale_date DESC;
END$$

DELIMITER ;

-- ============================================
-- Comments on Stored Procedures
-- ============================================
-- add_product: Comprehensive product creation with validation
-- generate_bill: Complete bill generation with items and totals
-- get_low_stock_products: Inventory monitoring with threshold
-- get_monthly_sales_report: Comprehensive sales analysis
-- process_sale: Complete sale transaction processing
-- add_sale_item: Add item to existing sale
-- get_product_statistics: Detailed product performance analysis

-- ============================================
-- Stored Procedures Implementation Complete
-- ============================================