-- ============================================
-- Inventory and Billing Management System
-- Database Triggers Implementation
-- Task 1.2: Implement Database Triggers
-- ============================================

USE inventory_db;

-- ============================================
-- Trigger 1: Reduce product quantity after sale
-- Purpose: Automatically update product stock when sale details are inserted
-- ============================================
DELIMITER $$

CREATE TRIGGER trg_after_sale_detail_insert
AFTER INSERT ON sales_details
FOR EACH ROW
BEGIN
    DECLARE current_stock INT;
    
    -- Get current stock
    SELECT quantity INTO current_stock 
    FROM products 
    WHERE id = NEW.product_id
    FOR UPDATE;
    
    -- Update product quantity
    UPDATE products 
    SET quantity = current_stock - NEW.quantity,
        updated_at = CURRENT_TIMESTAMP
    WHERE id = NEW.product_id;
    
    -- Log the stock change
    INSERT INTO audit_log (
        user_id, 
        action_type, 
        table_name, 
        record_id, 
        old_values, 
        new_values
    ) VALUES (
        (SELECT user_id FROM sales WHERE id = NEW.sale_id),
        'STOCK_UPDATE',
        'products',
        NEW.product_id,
        JSON_OBJECT('old_quantity', current_stock),
        JSON_OBJECT('new_quantity', current_stock - NEW.quantity)
    );
END$$

DELIMITER ;

-- ============================================
-- Trigger 2: Prevent sale if stock is insufficient
-- Purpose: Validate stock availability before inserting sale details
-- ============================================
DELIMITER $$

CREATE TRIGGER trg_before_sale_detail_insert
BEFORE INSERT ON sales_details
FOR EACH ROW
BEGIN
    DECLARE product_quantity INT;
    DECLARE product_name VARCHAR(200);
    
    -- Get product quantity and name
    SELECT quantity, name INTO product_quantity, product_name
    FROM products 
    WHERE id = NEW.product_id;
    
    -- Check if product exists
    IF product_quantity IS NULL THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Product does not exist';
    END IF;
    
    -- Check if sufficient stock is available
    IF product_quantity < NEW.quantity THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = CONCAT('Insufficient stock for product: ', product_name, 
                                  '. Available: ', product_quantity, ', Requested: ', NEW.quantity);
    END IF;
    
    -- Validate unit price (should match or be derived from product price)
    -- This is a business rule: sale price should not be less than 80% of product price
    DECLARE product_price DECIMAL(10,2);
    SELECT price INTO product_price FROM products WHERE id = NEW.product_id;
    
    IF NEW.unit_price < (product_price * 0.8) THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = CONCAT('Sale price too low for product: ', product_name,
                                  '. Minimum allowed: ', ROUND(product_price * 0.8, 2));
    END IF;
END$$

DELIMITER ;

-- ============================================
-- Trigger 3: Log every sale into audit_log table
-- Purpose: Create audit trail for all sales transactions
-- ============================================
DELIMITER $$

CREATE TRIGGER trg_after_sale_insert
AFTER INSERT ON sales
FOR EACH ROW
BEGIN
    -- Log the sale creation
    INSERT INTO audit_log (
        user_id, 
        action_type, 
        table_name, 
        record_id, 
        old_values, 
        new_values
    ) VALUES (
        NEW.user_id,
        'SALE_CREATED',
        'sales',
        NEW.id,
        NULL,
        JSON_OBJECT(
            'bill_number', NEW.bill_number,
            'total_amount', NEW.total_amount,
            'payment_method', NEW.payment_method,
            'sale_date', NEW.sale_date
        )
    );
END$$

DELIMITER ;

-- ============================================
-- Trigger 4: Update product timestamps on update
-- Purpose: Ensure updated_at is always current when product is modified
-- ============================================
DELIMITER $$

CREATE TRIGGER trg_before_product_update
BEFORE UPDATE ON products
FOR EACH ROW
BEGIN
    -- Set updated_at to current timestamp
    SET NEW.updated_at = CURRENT_TIMESTAMP;
    
    -- Log the product update if significant changes occur
    IF OLD.name != NEW.name OR OLD.price != NEW.price OR OLD.quantity != NEW.quantity THEN
        INSERT INTO audit_log (
            user_id, 
            action_type, 
            table_name, 
            record_id, 
            old_values, 
            new_values
        ) VALUES (
            NULL, -- System-generated update
            'PRODUCT_UPDATED',
            'products',
            NEW.id,
            JSON_OBJECT(
                'old_name', OLD.name,
                'old_price', OLD.price,
                'old_quantity', OLD.quantity
            ),
            JSON_OBJECT(
                'new_name', NEW.name,
                'new_price', NEW.price,
                'new_quantity', NEW.quantity
            )
        );
    END IF;
END$$

DELIMITER ;

-- ============================================
-- Trigger 5: Validate sale total matches sum of details
-- Purpose: Ensure data integrity between sales and sales_details
-- ============================================
DELIMITER $$

CREATE TRIGGER trg_after_sale_details_complete
AFTER INSERT ON sales_details
FOR EACH ROW
BEGIN
    DECLARE calculated_total DECIMAL(10,2);
    
    -- Calculate total from all sale details for this sale
    SELECT SUM(subtotal) INTO calculated_total
    FROM sales_details
    WHERE sale_id = NEW.sale_id;
    
    -- Update the sales table with calculated total
    UPDATE sales
    SET total_amount = calculated_total
    WHERE id = NEW.sale_id;
END$$

DELIMITER ;

-- ============================================
-- Trigger 6: Prevent product deletion if referenced in sales
-- Purpose: Maintain referential integrity
-- ============================================
DELIMITER $$

CREATE TRIGGER trg_before_product_delete
BEFORE DELETE ON products
FOR EACH ROW
BEGIN
    DECLARE sale_count INT;
    
    -- Check if product exists in sales_details
    SELECT COUNT(*) INTO sale_count
    FROM sales_details
    WHERE product_id = OLD.id;
    
    IF sale_count > 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = CONCAT('Cannot delete product "', OLD.name, 
                                  '" because it is referenced in ', sale_count, ' sales');
    END IF;
END$$

DELIMITER ;

-- ============================================
-- Trigger 7: Log user login activity
-- Purpose: Track user authentication for security monitoring
-- ============================================
DELIMITER $$

CREATE TRIGGER trg_after_user_login_update
AFTER UPDATE ON users
FOR EACH ROW
BEGIN
    -- Only log when last_login is updated
    IF OLD.last_login != NEW.last_login OR (OLD.last_login IS NULL AND NEW.last_login IS NOT NULL) THEN
        INSERT INTO audit_log (
            user_id, 
            action_type, 
            table_name, 
            record_id, 
            old_values, 
            new_values
        ) VALUES (
            NEW.id,
            'USER_LOGIN',
            'users',
            NEW.id,
            JSON_OBJECT('old_last_login', OLD.last_login),
            JSON_OBJECT('new_last_login', NEW.last_login)
        );
    END IF;
END$$

DELIMITER ;

-- ============================================
-- Trigger 8: Validate payment received amount
-- Purpose: Ensure payment received is at least total amount
-- ============================================
DELIMITER $$

CREATE TRIGGER trg_before_sale_insert
BEFORE INSERT ON sales
FOR EACH ROW
BEGIN
    -- Calculate change amount
    SET NEW.change_amount = NEW.payment_received - NEW.total_amount;
    
    -- Validate payment received is sufficient
    IF NEW.payment_received < NEW.total_amount THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = CONCAT('Payment received (', NEW.payment_received, 
                                  ') is less than total amount (', NEW.total_amount, ')');
    END IF;
    
    -- Validate change amount is non-negative
    IF NEW.change_amount < 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Change amount cannot be negative';
    END IF;
    
    -- Generate bill number if not provided (format: BILL-YYYYMMDD-XXXX)
    IF NEW.bill_number IS NULL OR NEW.bill_number = '' THEN
        SET NEW.bill_number = CONCAT('BILL-', DATE_FORMAT(NEW.sale_date, '%Y%m%d'), '-', 
                                   LPAD((SELECT COUNT(*) FROM sales 
                                         WHERE DATE(sale_date) = DATE(NEW.sale_date)) + 1, 4, '0'));
    END IF;
END$$

DELIMITER ;

-- ============================================
-- Comments on Triggers
-- ============================================
-- trg_after_sale_detail_insert: Automatically reduces product stock after sale
-- trg_before_sale_detail_insert: Prevents sales with insufficient stock
-- trg_after_sale_insert: Creates audit trail for sales
-- trg_before_product_update: Updates product timestamps and logs changes
-- trg_after_sale_details_complete: Ensures sales total matches sum of details
-- trg_before_product_delete: Prevents deletion of products referenced in sales
-- trg_after_user_login_update: Logs user login activity
-- trg_before_sale_insert: Validates payment and generates bill numbers

-- ============================================
-- Trigger Implementation Complete
-- ============================================