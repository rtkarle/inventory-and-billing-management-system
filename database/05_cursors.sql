-- ============================================
-- Inventory and Billing Management System
-- Database Cursors Implementation
-- Task 1.5: Implement Cursors
-- ============================================

USE inventory_db;

-- ============================================
-- Procedure: calculate_total_revenue_cursor
-- Purpose: Use cursor to iterate sales and calculate total revenue
-- Demonstrates: Basic cursor usage with loop
-- ============================================
DELIMITER $$

CREATE PROCEDURE calculate_total_revenue_cursor(
    IN p_start_date DATE,
    IN p_end_date DATE,
    OUT p_total_revenue DECIMAL(15,2),
    OUT p_total_transactions INT,
    OUT p_processing_time_ms INT
)
BEGIN
    DECLARE v_done INT DEFAULT FALSE;
    DECLARE v_sale_amount DECIMAL(10,2);
    DECLARE v_sale_count INT DEFAULT 0;
    DECLARE v_cumulative_revenue DECIMAL(15,2) DEFAULT 0;
    DECLARE v_start_time BIGINT;
    DECLARE v_end_time BIGINT;
    
    -- Cursor declaration
    DECLARE sales_cursor CURSOR FOR
        SELECT total_amount
        FROM sales
        WHERE DATE(sale_date) BETWEEN p_start_date AND p_end_date
        ORDER BY sale_date;
    
    -- Handler for cursor completion
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_done = TRUE;
    
    -- Start timing
    SET v_start_time = UNIX_TIMESTAMP(UTC_TIMESTAMP(6)) * 1000000 + MICROSECOND(UTC_TIMESTAMP(6));
    
    -- Open cursor
    OPEN sales_cursor;
    
    -- Process each sale
    sales_loop: LOOP
        FETCH sales_cursor INTO v_sale_amount;
        
        IF v_done THEN
            LEAVE sales_loop;
        END IF;
        
        -- Accumulate revenue and count
        SET v_cumulative_revenue = v_cumulative_revenue + v_sale_amount;
        SET v_sale_count = v_sale_count + 1;
    END LOOP;
    
    -- Close cursor
    CLOSE sales_cursor;
    
    -- End timing
    SET v_end_time = UNIX_TIMESTAMP(UTC_TIMESTAMP(6)) * 1000000 + MICROSECOND(UTC_TIMESTAMP(6));
    
    -- Set output parameters
    SET p_total_revenue = v_cumulative_revenue;
    SET p_total_transactions = v_sale_count;
    SET p_processing_time_ms = (v_end_time - v_start_time) / 1000; -- Convert to milliseconds
    
    -- Return results
    SELECT 
        p_start_date AS start_date,
        p_end_date AS end_date,
        p_total_transactions AS total_transactions,
        p_total_revenue AS total_revenue,
        ROUND(p_total_revenue / NULLIF(p_total_transactions, 0), 2) AS average_transaction_value,
        p_processing_time_ms AS processing_time_ms;
    
    -- Log the operation
    INSERT INTO audit_log (
        action_type, table_name, new_values
    ) VALUES (
        'REVENUE_CALCULATION', 'sales',
        JSON_OBJECT(
            'start_date', p_start_date,
            'end_date', p_end_date,
            'total_revenue', p_total_revenue,
            'total_transactions', p_total_transactions,
            'processing_time_ms', p_processing_time_ms
        )
    );
END$$

DELIMITER ;

-- ============================================
-- Procedure: generate_detailed_report_cursor
-- Purpose: Use cursor to generate detailed sales report summary
-- Demonstrates: Advanced cursor with multiple tables and calculations
-- ============================================
DELIMITER $$

CREATE PROCEDURE generate_detailed_report_cursor(
    IN p_report_date DATE
)
BEGIN
    DECLARE v_done INT DEFAULT FALSE;
    DECLARE v_sale_id INT;
    DECLARE v_bill_number VARCHAR(50);
    DECLARE v_sale_date DATETIME;
    DECLARE v_total_amount DECIMAL(10,2);
    DECLARE v_user_id INT;
    DECLARE v_username VARCHAR(50);
    DECLARE v_item_count INT;
    DECLARE v_total_items INT DEFAULT 0;
    DECLARE v_total_revenue DECIMAL(15,2) DEFAULT 0;
    DECLARE v_report_id INT;
    
    -- Temporary table for report results
    CREATE TEMPORARY TABLE IF NOT EXISTS temp_sales_report (
        sale_id INT PRIMARY KEY,
        bill_number VARCHAR(50),
        sale_date DATETIME,
        total_amount DECIMAL(10,2),
        user_id INT,
        username VARCHAR(50),
        item_count INT,
        processing_time_ms INT
    );
    
    TRUNCATE TABLE temp_sales_report;
    
    -- Cursor declaration for sales
    DECLARE sales_cursor CURSOR FOR
        SELECT 
            s.id, s.bill_number, s.sale_date, s.total_amount,
            s.user_id, u.username
        FROM sales s
        JOIN users u ON s.user_id = u.id
        WHERE DATE(s.sale_date) = p_report_date
        ORDER BY s.sale_date;
    
    -- Handler for cursor completion
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_done = TRUE;
    
    -- Open cursor
    OPEN sales_cursor;
    
    -- Process each sale
    sales_loop: LOOP
        DECLARE v_start_time BIGINT;
        DECLARE v_end_time BIGINT;
        
        FETCH sales_cursor INTO 
            v_sale_id, v_bill_number, v_sale_date, v_total_amount,
            v_user_id, v_username;
        
        IF v_done THEN
            LEAVE sales_loop;
        END IF;
        
        -- Start timing for this sale
        SET v_start_time = UNIX_TIMESTAMP(UTC_TIMESTAMP(6)) * 1000000 + MICROSECOND(UTC_TIMESTAMP(6));
        
        -- Count items in this sale
        SELECT COUNT(*) INTO v_item_count
        FROM sales_details
        WHERE sale_id = v_sale_id;
        
        -- Accumulate totals
        SET v_total_items = v_total_items + v_item_count;
        SET v_total_revenue = v_total_revenue + v_total_amount;
        
        -- End timing
        SET v_end_time = UNIX_TIMESTAMP(UTC_TIMESTAMP(6)) * 1000000 + MICROSECOND(UTC_TIMESTAMP(6));
        
        -- Insert into temporary table
        INSERT INTO temp_sales_report (
            sale_id, bill_number, sale_date, total_amount,
            user_id, username, item_count, processing_time_ms
        ) VALUES (
            v_sale_id, v_bill_number, v_sale_date, v_total_amount,
            v_user_id, v_username, v_item_count, 
            (v_end_time - v_start_time) / 1000
        );
    END LOOP;
    
    -- Close cursor
    CLOSE sales_cursor;
    
    -- Generate report summary
    SELECT 
        p_report_date AS report_date,
        COUNT(*) AS total_sales,
        v_total_items AS total_items_sold,
        v_total_revenue AS total_revenue,
        ROUND(AVG(total_amount), 2) AS average_sale_amount,
        ROUND(AVG(item_count), 2) AS average_items_per_sale,
        SUM(processing_time_ms) AS total_processing_time_ms,
        ROUND(AVG(processing_time_ms), 2) AS average_processing_time_ms
    FROM temp_sales_report;
    
    -- Detailed sales list
    SELECT 
        sale_id,
        bill_number,
        sale_date,
        total_amount,
        username AS cashier,
        item_count,
        processing_time_ms
    FROM temp_sales_report
    ORDER BY sale_date;
    
    -- Cashier performance summary
    SELECT 
        user_id,
        username,
        COUNT(*) AS sales_count,
        SUM(total_amount) AS total_sales_amount,
        ROUND(AVG(total_amount), 2) AS average_sale_amount,
        SUM(item_count) AS total_items_sold,
        SUM(processing_time_ms) AS total_processing_time
    FROM temp_sales_report
    GROUP BY user_id, username
    ORDER BY total_sales_amount DESC;
    
    -- Hourly sales distribution
    SELECT 
        HOUR(sale_date) AS hour_of_day,
        COUNT(*) AS sales_count,
        SUM(total_amount) AS hourly_revenue,
        ROUND(AVG(total_amount), 2) AS average_sale_amount,
        SUM(item_count) AS hourly_items_sold
    FROM temp_sales_report
    GROUP BY HOUR(sale_date)
    ORDER BY hour_of_day;
    
    -- Cleanup
    DROP TEMPORARY TABLE IF EXISTS temp_sales_report;
    
    -- Log report generation
    INSERT INTO audit_log (
        action_type, table_name, new_values
    ) VALUES (
        'DETAILED_REPORT_GENERATED', 'sales',
        JSON_OBJECT(
            'report_date', p_report_date,
            'total_sales', (SELECT COUNT(*) FROM sales WHERE DATE(sale_date) = p_report_date),
            'total_revenue', v_total_revenue,
            'generated_at', NOW()
        )
    );
END$$

DELIMITER ;

-- ============================================
-- Procedure: update_product_categories_cursor
-- Purpose: Use cursor to update product categories in batch
-- Demonstrates: Cursor with update operations and error handling
-- ============================================
DELIMITER $$

CREATE PROCEDURE update_product_categories_cursor(
    IN p_old_category_id INT,
    IN p_new_category_id INT,
    OUT p_products_updated INT,
    OUT p_errors_encountered INT
)
BEGIN
    DECLARE v_done INT DEFAULT FALSE;
    DECLARE v_product_id INT;
    DECLARE v_product_name VARCHAR(200);
    DECLARE v_current_category_id INT;
    DECLARE v_update_count INT DEFAULT 0;
    DECLARE v_error_count INT DEFAULT 0;
    DECLARE v_error_message TEXT;
    
    -- Validate new category exists
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        GET DIAGNOSTICS CONDITION 1
            v_error_message = MESSAGE_TEXT;
        
        SET v_error_count = v_error_count + 1;
        
        INSERT INTO audit_log (
            action_type, table_name, new_values
        ) VALUES (
            'CATEGORY_UPDATE_ERROR', 'products',
            JSON_OBJECT(
                'error', v_error_message,
                'old_category_id', p_old_category_id,
                'new_category_id', p_new_category_id
            )
        );
        
        -- Re-raise the error
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = v_error_message;
    END;
    
    -- Check if new category exists
    IF NOT EXISTS (SELECT 1 FROM categories WHERE id = p_new_category_id) THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = CONCAT('New category ID ', p_new_category_id, ' does not exist');
    END IF;
    
    -- Cursor declaration for products in old category
    DECLARE products_cursor CURSOR FOR
        SELECT id, name, category_id
        FROM products
        WHERE category_id = p_old_category_id
        ORDER BY id;
    
    -- Handler for cursor completion
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_done = TRUE;
    
    -- Start transaction
    START TRANSACTION;
    
    -- Open cursor
    OPEN products_cursor;
    
    -- Process each product
    products_loop: LOOP
        FETCH products_cursor INTO v_product_id, v_product_name, v_current_category_id;
        
        IF v_done THEN
            LEAVE products_loop;
        END IF;
        
        BEGIN
            DECLARE EXIT HANDLER FOR SQLEXCEPTION
            BEGIN
                GET DIAGNOSTICS CONDITION 1
                    v_error_message = MESSAGE_TEXT;
                
                SET v_error_count = v_error_count + 1;
                
                -- Log individual product error
                INSERT INTO audit_log (
                    action_type, table_name, record_id, new_values
                ) VALUES (
                    'PRODUCT_UPDATE_ERROR', 'products', v_product_id,
                    JSON_OBJECT(
                        'product_name', v_product_name,
                        'error', v_error_message,
                        'old_category', p_old_category_id,
                        'new_category', p_new_category_id
                    )
                );
                
                -- Continue with next product
            END;
            
            -- Update product category
            UPDATE products
            SET category_id = p_new_category_id,
                updated_at = CURRENT_TIMESTAMP
            WHERE id = v_product_id;
            
            SET v_update_count = v_update_count + 1;
            
            -- Log successful update
            INSERT INTO audit_log (
                action_type, table_name, record_id, old_values, new_values
            ) VALUES (
                'CATEGORY_UPDATED', 'products', v_product_id,
                JSON_OBJECT('old_category_id', v_current_category_id),
                JSON_OBJECT('new_category_id', p_new_category_id)
            );
        END;
    END LOOP;
    
    -- Close cursor
    CLOSE products_cursor;
    
    -- Commit transaction
    COMMIT;
    
    -- Set output parameters
    SET p_products_updated = v_update_count;
    SET p_errors_encountered = v_error_count;
    
    -- Return summary
    SELECT 
        p_old_category_id AS old_category_id,
        p_new_category_id AS new_category_id,
        p_products_updated AS products_updated,
        p_errors_encountered AS errors_encountered,
        CASE 
            WHEN p_errors_encountered = 0 THEN 'SUCCESS'
            WHEN p_products_updated > 0 THEN 'PARTIAL_SUCCESS'
            ELSE 'FAILED'
        END AS operation_status;
    
    -- Log batch operation
    INSERT INTO audit_log (
        action_type, table_name, new_values
    ) VALUES (
        'BATCH_CATEGORY_UPDATE', 'products',
        JSON_OBJECT(
            'old_category_id', p_old_category_id,
            'new_category_id', p_new_category_id,
            'products_updated', p_products_updated,
            'errors_encountered', p_errors_encountered,
            'status', CASE 
                WHEN p_errors_encountered = 0 THEN 'SUCCESS'
                WHEN p_products_updated > 0 THEN 'PARTIAL_SUCCESS'
                ELSE 'FAILED'
            END
        )
    );
END$$

DELIMITER ;

-- ============================================
-- Procedure: supplier_performance_analysis_cursor
-- Purpose: Use cursor to analyze supplier performance
-- Demonstrates: Complex cursor with multiple calculations and ranking
-- ============================================
DELIMITER $$

CREATE PROCEDURE supplier_performance_analysis_cursor(
    IN p_minimum_products INT,
    IN p_analysis_period_months INT
)
BEGIN
    DECLARE v_done INT DEFAULT FALSE;
    DECLARE v_supplier_id INT;
    DECLARE v_supplier_name VARCHAR(200);
    DECLARE v_total_products INT;
    DECLARE v_total_stock_value DECIMAL(15,2);
    DECLARE v_total_sales_revenue DECIMAL(15,2);
    DECLARE v_average_product_price DECIMAL(10,2);
    DECLARE v_stock_turnover_ratio DECIMAL(10,4);
    DECLARE v_performance_score DECIMAL(10,2);
    
    -- Temporary table for supplier analysis
    CREATE TEMPORARY TABLE IF NOT EXISTS temp_supplier_analysis (
        supplier_id INT PRIMARY KEY,
        supplier_name VARCHAR(200),
        total_products INT,
        total_stock_value DECIMAL(15,2),
        total_sales_revenue DECIMAL(15,2),
        average_product_price DECIMAL(10,2),
        stock_turnover_ratio DECIMAL(10,4),
        performance_score DECIMAL(10,2),
        performance_rank INT
    );
    
    TRUNCATE TABLE temp_supplier_analysis;
    
    -- Cursor declaration for suppliers
    DECLARE suppliers_cursor CURSOR FOR
        SELECT 
            s.id,
            s.name,
            COUNT(p.id) AS product_count,
            SUM(p.price * p.quantity) AS stock_value
        FROM suppliers s
        LEFT JOIN products p ON s.id = p.supplier_id
        GROUP BY s.id, s.name
        HAVING COUNT(p.id) >= p_minimum_products
        ORDER BY s.id;
    
    -- Handler for cursor completion
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_done = TRUE;
    
    -- Open cursor
    OPEN suppliers_cursor;
    
    -- Process each supplier
    suppliers_loop: LOOP
        FETCH suppliers_cursor INTO 
            v_supplier_id, v_supplier_name, v_total_products, v_total_stock_value;
        
        IF v_done THEN
            LEAVE suppliers_loop;
        END IF;
        
        -- Calculate sales revenue for the analysis period
        SELECT 
            COALESCE(SUM(sd.subtotal), 0),
            COALESCE(AVG(p.price), 0)
        INTO 
            v_total_sales_revenue,
            v_average_product_price
        FROM products p
        LEFT JOIN sales_details sd ON p.id = sd.product_id
        LEFT JOIN sales s ON sd.sale_id = s.id
        WHERE p.supplier_id = v_supplier_id
            AND s.sale_date >= DATE_SUB(CURDATE(), INTERVAL p_analysis_period_months MONTH);
        
        -- Calculate stock turnover ratio
        IF v_total_stock_value > 0 THEN
            SET v_stock_turnover_ratio = v_total_sales_revenue / v_total_stock_value;
        ELSE
            SET v_stock_turnover_ratio = 0;
        END IF;
        
        -- Calculate performance score (weighted formula)
        SET v_performance_score = 
            (v_total_products * 0.2) + 
            (LOG10(NULLIF(v_total_sales_revenue, 0) + 1) * 0.4) + 
            (v_stock_turnover_ratio * 0.4);
        
        -- Insert into temporary table
        INSERT INTO temp_supplier_analysis (
            supplier_id, supplier_name, total_products, total_stock_value,
            total_sales_revenue, average_product_price, stock_turnover_ratio,
            performance_score, performance_rank
        ) VALUES (
            v_supplier_id, v_supplier_name, v_total_products, v_total_stock_value,
            v_total_sales_revenue, v_average_product_price, v_stock_turnover_ratio,
            v_performance_score, 0
        );
    END LOOP;
    
    -- Close cursor
    CLOSE suppliers_cursor;
    
    -- Calculate ranks
    UPDATE temp_supplier_analysis
    SET performance_rank = (
        SELECT COUNT(*) + 1
        FROM temp_supplier_analysis t2
        WHERE t2.performance_score > temp_supplier_analysis.performance_score
    );
    
    -- Generate analysis report
    SELECT 
        'Supplier Performance Analysis' AS report_title,
        p_analysis_period_months AS analysis_period_months,
        p_minimum_products AS minimum_products_threshold,
        COUNT(*) AS total_suppliers_analyzed,
        ROUND(AVG(performance_score), 2) AS average_performance_score,
        ROUND(AVG(stock_turnover_ratio), 4) AS average_turnover_ratio,
        SUM(total_sales_revenue) AS total_revenue_analyzed,
        SUM(total_stock_value) AS total_stock_value_analyzed
    FROM temp_supplier_analysis;
    
    -- Top performers
    SELECT 
        performance_rank AS rank,
        supplier_id,
        supplier_name,
        total_products,
        ROUND(total_stock_value, 2) AS stock_value,
        ROUND(total_sales_revenue, 2) AS sales_revenue,
        ROUND(average_product_price, 2) AS avg_product_price,
        ROUND(stock_turnover_ratio, 4) AS turnover_ratio,
        ROUND(performance_score, 2) AS performance_score,
        CASE 
            WHEN performance_rank <= 3 THEN 'TOP_PERFORMER'
            WHEN performance_rank <= 10 THEN 'GOOD_PERFORMER'
            WHEN performance_rank <= 20 THEN 'AVERAGE_PERFORMER'
            ELSE 'NEEDS_IMPROVEMENT'
        END AS performance_category
    FROM temp_supplier_analysis
    ORDER BY performance_rank
    LIMIT 20;
    
    -- Performance distribution
    SELECT 
        CASE 
            WHEN performance_score >= 8 THEN 'Excellent (8-10)'
            WHEN performance_score >= 6 THEN 'Good (6-7.9)'
            WHEN performance_score >= 4 THEN 'Average (4-5.9)'
            WHEN performance_score >= 2 THEN 'Below Average (2-3.9)'
            ELSE 'Poor (0-1.9)'
        END AS performance_range,
        COUNT(*) AS supplier_count,
        ROUND(AVG(total_products), 1) AS avg_products,
        ROUND(AVG(total_sales_revenue), 2) AS avg_revenue,
        ROUND(AVG(stock_turnover_ratio), 4) AS avg_turnover
    FROM temp_supplier_analysis
    GROUP BY 
        CASE 
            WHEN performance_score >= 8 THEN 'Excellent (8-10)'
            WHEN performance_score >= 6 THEN 'Good (6-7.9)'
            WHEN performance_score >= 4 THEN 'Average (4-5.9)'
            WHEN performance_score >= 2 THEN 'Below Average (2-3.9)'
            ELSE 'Poor (0-1.9)'
        END
    ORDER BY 
        CASE 
            WHEN performance_score >= 8 THEN 1
            WHEN performance_score >= 6 THEN 2
            WHEN performance_score >= 4 THEN 3
            WHEN performance_score >= 2 THEN 4
            ELSE 5
        END;
    
    -- Recommendations
    SELECT 
        'RECOMMENDATIONS' AS section,
        CONCAT('Focus on suppliers in "Needs Improvement" category (', 
               COUNT(*), ' suppliers)') AS recommendation,
        'Review product pricing, stock levels, or consider alternative suppliers' AS action
    FROM temp_supplier_analysis
    WHERE performance_rank > 20
    UNION ALL
    SELECT 
        'RECOMMENDATIONS',
        CONCAT('Top ', 
               LEAST(5, COUNT(*)), 
               ' performers should be prioritized for relationship building'),
        'Consider volume discounts, exclusive products, or partnership agreements'
    FROM temp_supplier_analysis
    WHERE performance_rank <= 5;
    
    -- Cleanup
    DROP TEMPORARY TABLE IF EXISTS temp_supplier_analysis;
    
    -- Log analysis
    INSERT INTO audit_log (
        action_type, table_name, new_values
    ) VALUES (
        'SUPPLIER_PERFORMANCE_ANALYSIS', 'suppliers',
        JSON_OBJECT(
            'analysis_period_months', p_analysis_period_months,
            'minimum_products', p_minimum_products,
            'generated_at', NOW()
        )
    );
END$$

DELIMITER ;

-- ============================================
-- Procedure: inventory_reconciliation_cursor
-- Purpose: Use cursor to reconcile inventory with sales data
-- Demonstrates: Cursor with complex validation and discrepancy detection
-- ============================================
DELIMITER $$

CREATE PROCEDURE inventory_reconciliation_cursor(
    OUT p_total_discrepancies INT,
    OUT p_total_products_checked INT,
    OUT p_reconciliation_status VARCHAR(50)
)
BEGIN
    DECLARE v_done INT DEFAULT FALSE;
    DECLARE v_product_id INT;
    DECLARE v_product_name VARCHAR(200);
    DECLARE v_recorded_quantity INT;
    DECLARE v_calculated_quantity INT;
    DECLARE v_discrepancy INT;
    DECLARE v_discrepancy_count INT DEFAULT 0;
    DECLARE v_product_count INT DEFAULT 0;
    DECLARE v_start_time DATETIME DEFAULT NOW();
    
    -- Temporary table for discrepancies
    CREATE TEMPORARY TABLE IF NOT EXISTS temp_inventory_discrepancies (
        product_id INT PRIMARY KEY,
        product_name VARCHAR(200),
        recorded_quantity INT,
        calculated_quantity INT,
        discrepancy INT,
        discrepancy_percentage DECIMAL(10,2),
        severity VARCHAR(20)
    );
    
    TRUNCATE TABLE temp_inventory_discrepancies;
    
    -- Cursor declaration for all products
    DECLARE products_cursor CURSOR FOR
        SELECT 
            p.id,
            p.name,
            p.quantity
        FROM products p
        ORDER BY p.id;
    
    -- Handler for cursor completion
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_done = TRUE;
    
    -- Open cursor
    OPEN products_cursor;
    
    -- Process each product
    products_loop: LOOP
        FETCH products_cursor INTO 
            v_product_id, v_product_name, v_recorded_quantity;
        
        IF v_done THEN
            LEAVE products_loop;
        END IF;
        
        SET v_product_count = v_product_count + 1;
        
        -- Calculate expected quantity based on sales
        SELECT 
            COALESCE((
                SELECT initial_quantity - COALESCE(SUM(sd.quantity), 0)
                FROM (
                    SELECT 
                        COALESCE((
                            SELECT quantity 
                            FROM products 
                            WHERE id = v_product_id
                            ORDER BY created_at 
                            LIMIT 1
                        ), 0) AS initial_quantity
                ) AS init
                CROSS JOIN (
                    SELECT SUM(quantity) AS total_sold
                    FROM sales_details 
                    WHERE product_id = v_product_id
                ) AS sales
            ), v_recorded_quantity)
        INTO v_calculated_quantity;
        
        -- Calculate discrepancy
        SET v_discrepancy = v_recorded_quantity - v_calculated_quantity;
        
        -- If discrepancy found, record it
        IF v_discrepancy != 0 THEN
            SET v_discrepancy_count = v_discrepancy_count + 1;
            
            INSERT INTO temp_inventory_discrepancies (
                product_id, product_name, recorded_quantity,
                calculated_quantity, discrepancy, discrepancy_percentage,
                severity
            ) VALUES (
                v_product_id, v_product_name, v_recorded_quantity,
                v_calculated_quantity, v_discrepancy,
                ROUND(ABS(v_discrepancy) * 100.0 / NULLIF(v_recorded_quantity, 0), 2),
                CASE 
                    WHEN ABS(v_discrepancy) > 100 OR ABS(v_discrepancy) > (v_recorded_quantity * 0.5) THEN 'CRITICAL'
                    WHEN ABS(v_discrepancy) > 10 THEN 'HIGH'
                    WHEN ABS(v_discrepancy) > 0 THEN 'MEDIUM'
                    ELSE 'LOW'
                END
            );
        END IF;
    END LOOP;
    
    -- Close cursor
    CLOSE products_cursor;
    
    -- Set output parameters
    SET p_total_discrepancies = v_discrepancy_count;
    SET p_total_products_checked = v_product_count;
    SET p_reconciliation_status = CASE 
        WHEN v_discrepancy_count = 0 THEN 'PERFECT'
        WHEN v_discrepancy_count <= v_product_count * 0.01 THEN 'GOOD'
        WHEN v_discrepancy_count <= v_product_count * 0.05 THEN 'ACCEPTABLE'
        ELSE 'POOR'
    END;
    
    -- Generate reconciliation report
    SELECT 
        v_start_time AS reconciliation_start,
        NOW() AS reconciliation_end,
        TIMEDIFF(NOW(), v_start_time) AS duration,
        p_total_products_checked AS products_checked,
        p_total_discrepancies AS discrepancies_found,
        p_reconciliation_status AS reconciliation_status,
        ROUND(p_total_discrepancies * 100.0 / NULLIF(p_total_products_checked, 0), 2) AS discrepancy_rate;
    
    -- Critical discrepancies
    SELECT 
        'CRITICAL DISCREPANCIES' AS section,
        COUNT(*) AS count,
        SUM(ABS(discrepancy)) AS total_units_discrepancy,
        ROUND(AVG(discrepancy_percentage), 2) AS avg_discrepancy_percentage
    FROM temp_inventory_discrepancies
    WHERE severity = 'CRITICAL';
    
    -- All discrepancies
    IF v_discrepancy_count > 0 THEN
        SELECT 
            severity,
            COUNT(*) AS discrepancy_count,
            SUM(ABS(discrepancy)) AS total_units_off,
            ROUND(AVG(discrepancy_percentage), 2) AS avg_discrepancy_pct,
            GROUP_CONCAT(product_name ORDER BY ABS(discrepancy) DESC LIMIT 5) AS top_affected_products
        FROM temp_inventory_discrepancies
        GROUP BY severity
        ORDER BY 
            CASE severity
                WHEN 'CRITICAL' THEN 1
                WHEN 'HIGH' THEN 2
                WHEN 'MEDIUM' THEN 3
                WHEN 'LOW' THEN 4
            END;
        
        -- Detailed discrepancy list
        SELECT 
            product_id,
            product_name,
            recorded_quantity,
            calculated_quantity,
            discrepancy,
            discrepancy_percentage,
            severity,
            CASE 
                WHEN discrepancy > 0 THEN 'OVERSTATED'
                ELSE 'UNDERSTATED'
            END AS discrepancy_type
        FROM temp_inventory_discrepancies
        ORDER BY ABS(discrepancy) DESC
        LIMIT 20;
    END IF;
    
    -- Cleanup
    DROP TEMPORARY TABLE IF EXISTS temp_inventory_discrepancies;
    
    -- Log reconciliation
    INSERT INTO audit_log (
        action_type, table_name, new_values
    ) VALUES (
        'INVENTORY_RECONCILIATION', 'products',
        JSON_OBJECT(
            'products_checked', p_total_products_checked,
            'discrepancies_found', p_total_discrepancies,
            'reconciliation_status', p_reconciliation_status,
            'discrepancy_rate', ROUND(p_total_discrepancies * 100.0 / NULLIF(p_total_products_checked, 0), 2),
            'duration', TIMEDIFF(NOW(), v_start_time)
        )
    );
END$$

DELIMITER ;

-- ============================================
-- Comments on Cursor Procedures
-- ============================================
-- calculate_total_revenue_cursor: Basic cursor for revenue calculation with timing
-- generate_detailed_report_cursor: Advanced cursor for detailed sales reporting
-- update_product_categories_cursor: Cursor with error handling for batch updates
-- supplier_performance_analysis_cursor: Complex cursor for supplier performance analysis
-- inventory_reconciliation_cursor: Cursor for inventory validation and discrepancy detection

-- ============================================
-- Best Practices Demonstrated
-- ============================================
-- 1. Always declare handlers for NOT FOUND condition
-- 2. Close cursors after use to free resources
-- 3. Use transactions for data consistency in update operations
-- 4. Implement proper error handling and logging
-- 5. Use temporary tables for intermediate results in complex operations
-- 6. Include performance timing for optimization
-- 7. Provide comprehensive output and status reporting
-- 8. Log all operations for audit trail

-- ============================================
-- Cursors Implementation Complete
-- ============================================