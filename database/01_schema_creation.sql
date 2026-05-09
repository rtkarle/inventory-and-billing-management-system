-- ============================================
-- Inventory and Billing Management System
-- Database Schema Creation Script
-- Task 1.1: Design and Create MySQL Database Schema
-- ============================================

-- Create database if it doesn't exist
CREATE DATABASE IF NOT EXISTS inventory_db;
USE inventory_db;

-- ============================================
-- Table: users
-- Purpose: Store user information for authentication and authorization
-- ============================================
CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'STAFF') NOT NULL DEFAULT 'STAFF',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP NULL,
    is_active BOOLEAN DEFAULT TRUE,
    
    INDEX idx_username (username),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Table: categories
-- Purpose: Product categorization for better organization
-- ============================================
CREATE TABLE categories (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Table: suppliers
-- Purpose: Supplier information for product sourcing
-- ============================================
CREATE TABLE suppliers (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(200) NOT NULL,
    contact_person VARCHAR(100),
    email VARCHAR(100),
    phone VARCHAR(20),
    address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    INDEX idx_name (name),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Table: products
-- Purpose: Store product information and inventory levels
-- ============================================
CREATE TABLE products (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    category_id INT NOT NULL,
    price DECIMAL(10, 2) NOT NULL CHECK (price >= 0),
    quantity INT NOT NULL DEFAULT 0 CHECK (quantity >= 0),
    supplier_id INT NOT NULL,
    sku VARCHAR(50) UNIQUE,
    barcode VARCHAR(100),
    reorder_level INT DEFAULT 10,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Foreign key constraints
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT,
    FOREIGN KEY (supplier_id) REFERENCES suppliers(id) ON DELETE RESTRICT,
    
    -- Indexes for performance
    INDEX idx_name (name),
    INDEX idx_category (category_id),
    INDEX idx_supplier (supplier_id),
    INDEX idx_sku (sku),
    INDEX idx_price (price),
    INDEX idx_quantity (quantity),
    INDEX idx_reorder_level (reorder_level)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Table: sales
-- Purpose: Store sales transaction headers
-- ============================================
CREATE TABLE sales (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    bill_number VARCHAR(50) NOT NULL UNIQUE,
    total_amount DECIMAL(10, 2) NOT NULL CHECK (total_amount >= 0),
    payment_method ENUM('CASH', 'CARD', 'ONLINE') DEFAULT 'CASH',
    payment_received DECIMAL(10, 2) NOT NULL CHECK (payment_received >= 0),
    change_amount DECIMAL(10, 2) DEFAULT 0 CHECK (change_amount >= 0),
    sale_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    notes TEXT,
    
    -- Foreign key constraints
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT,
    
    -- Indexes for performance
    INDEX idx_bill_number (bill_number),
    INDEX idx_sale_date (sale_date),
    INDEX idx_user (user_id),
    INDEX idx_total_amount (total_amount)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Table: sales_details
-- Purpose: Store individual items in sales transactions
-- ============================================
CREATE TABLE sales_details (
    id INT PRIMARY KEY AUTO_INCREMENT,
    sale_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL CHECK (quantity > 0),
    unit_price DECIMAL(10, 2) NOT NULL CHECK (unit_price >= 0),
    subtotal DECIMAL(10, 2) NOT NULL CHECK (subtotal >= 0),
    
    -- Foreign key constraints
    FOREIGN KEY (sale_id) REFERENCES sales(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE RESTRICT,
    
    -- Indexes for performance
    INDEX idx_sale (sale_id),
    INDEX idx_product (product_id),
    INDEX idx_sale_product (sale_id, product_id),
    
    -- Ensure subtotal = quantity * unit_price
    CONSTRAINT chk_subtotal CHECK (subtotal = quantity * unit_price)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Table: audit_log
-- Purpose: Track all important system events for security and auditing
-- ============================================
CREATE TABLE audit_log (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NULL,
    action_type VARCHAR(50) NOT NULL,
    table_name VARCHAR(50) NOT NULL,
    record_id INT NULL,
    old_values JSON NULL,
    new_values JSON NULL,
    ip_address VARCHAR(45),
    user_agent TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Foreign key constraint (nullable because some actions may be system-generated)
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    
    -- Indexes for performance
    INDEX idx_action_type (action_type),
    INDEX idx_table_name (table_name),
    INDEX idx_record_id (record_id),
    INDEX idx_created_at (created_at),
    INDEX idx_user_action (user_id, action_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Additional Indexes for Performance Optimization
-- ============================================

-- Composite index for frequently joined queries
CREATE INDEX idx_products_category_supplier ON products(category_id, supplier_id);

-- Index for date-based sales queries
CREATE INDEX idx_sales_date_user ON sales(sale_date, user_id);

-- Index for product search (name and description)
CREATE FULLTEXT INDEX idx_products_search ON products(name, description);

-- Index for sales report queries
CREATE INDEX idx_sales_details_report ON sales_details(sale_id, product_id, quantity, subtotal);

-- ============================================
-- Comments on Tables
-- ============================================
ALTER TABLE users COMMENT = 'System users with authentication and authorization information';
ALTER TABLE categories COMMENT = 'Product categories for organization';
ALTER TABLE suppliers COMMENT = 'Product suppliers information';
ALTER TABLE products COMMENT = 'Product catalog with inventory tracking';
ALTER TABLE sales COMMENT = 'Sales transaction headers';
ALTER TABLE sales_details COMMENT = 'Individual items in sales transactions';
ALTER TABLE audit_log COMMENT = 'Audit trail for security and compliance';

-- ============================================
-- Database User Creation (Optional - for production)
-- ============================================
-- CREATE USER 'inventory_user'@'localhost' IDENTIFIED BY 'secure_password';
-- GRANT SELECT, INSERT, UPDATE, DELETE, EXECUTE ON inventory_db.* TO 'inventory_user'@'localhost';
-- FLUSH PRIVILEGES;

-- ============================================
-- Schema Creation Complete
-- ============================================