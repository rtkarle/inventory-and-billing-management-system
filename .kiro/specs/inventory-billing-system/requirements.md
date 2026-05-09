# Requirements Document: Inventory and Billing Management System

## Overview

This document specifies the functional and non-functional requirements for the Inventory and Billing Management System derived from the technical design. The system provides comprehensive inventory management, sales processing, and billing capabilities for retail or warehouse operations.

## Functional Requirements

### FR1: User Authentication and Authorization

**FR1.1**: The system shall authenticate users using username and password credentials.
- **Acceptance Criteria**: 
  - Users can log in with valid credentials
  - Invalid credentials result in authentication failure
  - Passwords are stored as hashed values (not plain text)
  - Failed login attempts are logged

**FR1.2**: The system shall implement role-based access control with two roles: ADMIN and STAFF.
- **Acceptance Criteria**:
  - ADMIN users can access all system features
  - STAFF users can only perform sales and view products
  - Role permissions are enforced throughout the application
  - Unauthorized access attempts are blocked

**FR1.3**: The system shall maintain user sessions with appropriate timeouts.
- **Acceptance Criteria**:
  - Sessions expire after 30 minutes of inactivity
  - Users can log out manually
  - Concurrent sessions from same user are prevented

### FR2: Product Management

**FR2.1**: The system shall allow CRUD operations on products.
- **Acceptance Criteria**:
  - ADMIN users can add, edit, and delete products
  - Product fields include: name, category, price, quantity, supplier
  - All fields have appropriate validation
  - Product deletions are prevented if referenced in sales

**FR2.2**: The system shall track inventory quantities in real-time.
- **Acceptance Criteria**:
  - Stock levels update immediately after sales
  - Restocking operations increase inventory counts
  - Current stock is always accurately reflected
  - Negative stock is prevented

**FR2.3**: The system shall provide product search and filtering capabilities.
- **Acceptance Criteria**:
  - Search by product name (partial match)
  - Filter by category
  - Sort by name, price, or quantity
  - Results display in paginated format

**FR2.4**: The system shall generate low stock alerts.
- **Acceptance Criteria**:
  - Configurable low stock threshold
  - Visual indicators for low stock products
  - Alert popup when accessing product management
  - Report of all low stock items

### FR3: Sales Processing

**FR3.1**: The system shall process complete sales transactions.
- **Acceptance Criteria**:
  - Users can add multiple products to a sale
  - Real-time calculation of subtotals and totals
  - Stock availability is validated before sale completion
  - Sales are atomic (all-or-nothing)

**FR3.2**: The system shall generate unique bill numbers for each sale.
- **Acceptance Criteria**:
  - Bill format: BILL-YYYYMMDD-XXXX
  - Sequential numbering per day
  - Guaranteed uniqueness
  - Bill number displayed on receipt

**FR3.3**: The system shall handle payment processing.
- **Acceptance Criteria**:
  - Support for cash payments
  - Calculation of change due
  - Payment amount validation
  - Receipt generation

**FR3.4**: The system shall update inventory automatically after sales.
- **Acceptance Criteria**:
  - Stock quantities reduce immediately
  - Database triggers enforce stock consistency
  - Concurrent sales maintain data integrity
  - Audit log records all stock changes

### FR4: Billing and Receipts

**FR4.1**: The system shall generate detailed bills for each sale.
- **Acceptance Criteria**:
  - Bill includes: bill number, date, items, quantities, prices, subtotals, total
  - Company header and footer information
  - Tax calculation if applicable
  - Clear formatting for printing

**FR4.2**: The system shall export bills to text files.
- **Acceptance Criteria**:
  - Bills saved in bills/ directory
  - Filename format: bill_[billnumber].txt
  - File contains complete bill information
  - Export operation is non-blocking

**FR4.3**: The system shall support bill reprinting.
- **Acceptance Criteria**:
  - Search bills by bill number or date
  - View bill details
  - Reprint option for existing bills
  - Audit trail of reprints

### FR5: Reporting

**FR5.1**: The system shall generate daily sales reports.
- **Acceptance Criteria**:
  - Total sales amount for the day
  - Number of transactions
  - Top selling products
  - Report export to CSV format

**FR5.2**: The system shall generate monthly sales reports.
- **Acceptance Criteria**:
  - Monthly sales summary
  - Comparison with previous month
  - Category-wise sales breakdown
  - Graphical representation option

**FR5.3**: The system shall provide inventory reports.
- **Acceptance Criteria**:
  - Current stock value
  - Low stock items list
  - Stock movement history
  - Supplier performance report

### FR6: Database Features

**FR6.1**: The system shall implement database triggers for business logic.
- **Acceptance Criteria**:
  - Trigger to reduce stock after sale
  - Trigger to prevent insufficient stock sales
  - Trigger to log all sales to audit table
  - Trigger to update product timestamps

**FR6.2**: The system shall use stored procedures for complex operations.
- **Acceptance Criteria**:
  - Procedure to add new product with validation
  - Procedure to generate complete bill
  - Procedure to get low stock products
  - Procedure to generate monthly sales report

**FR6.3**: The system shall implement database views for reporting.
- **Acceptance Criteria**:
  - View for sales summary (date, total, items count)
  - View for low stock products
  - View for daily sales totals
  - View for product performance

**FR6.4**: The system shall use cursors for report generation.
- **Acceptance Criteria**:
  - Cursor to iterate sales and calculate total revenue
  - Cursor to generate detailed report summary
  - Cursor to process batch updates
  - Proper cursor cleanup and error handling

### FR7: User Interface

**FR7.1**: The system shall provide a login screen.
- **Acceptance Criteria**:
  - Username and password fields
  - Login button
  - Error message display
  - Remember username option

**FR7.2**: The system shall provide role-specific dashboards.
- **Acceptance Criteria**:
  - ADMIN dashboard with all management options
  - STAFF dashboard focused on sales
  - Quick access to frequent operations
  - System status indicators

**FR7.3**: The system shall provide product management interface.
- **Acceptance Criteria**:
  - Grid display of products
  - Add/edit/delete buttons
  - Search and filter controls
  - Bulk operations support

**FR7.4**: The system shall provide billing interface.
- **Acceptance Criteria**:
  - Product search and selection
  - Cart display with quantities and prices
  - Real-time total calculation
  - Payment processing controls

## Non-Functional Requirements

### NFR1: Performance Requirements

**NFR1.1**: The system shall respond to user interactions within 2 seconds.
- **Measurement**: 95th percentile response time
- **Test Condition**: Normal operating load (10 concurrent users)
- **Scope**: All GUI operations except report generation

**NFR1.2**: The system shall handle up to 50 concurrent users.
- **Measurement**: Maximum concurrent authenticated sessions
- **Test Condition**: Peak business hours
- **Scope**: All system functions

**NFR1.3**: Sales transactions shall complete within 5 seconds.
- **Measurement**: End-to-end transaction time
- **Test Condition**: Typical sale with 10 items
- **Scope**: Complete sale processing including inventory update

### NFR2: Reliability Requirements

**NFR2.1**: The system shall have 99.5% availability during business hours.
- **Measurement**: Uptime percentage
- **Business Hours**: 8:00 AM - 10:00 PM, 7 days/week
- **Exclusions**: Scheduled maintenance

**NFR2.2**: Data loss shall not exceed 5 minutes of transactions in case of failure.
- **Measurement**: Recovery Point Objective (RPO)
- **Scope**: Sales and inventory data
- **Implementation**: Transaction logging and regular backups

**NFR2.3**: The system shall recover from database connection failures automatically.
- **Measurement**: Recovery Time Objective (RTO) < 30 seconds
- **Scope**: Database connectivity
- **Implementation**: Connection pooling with retry logic

### NFR3: Security Requirements

**NFR3.1**: All passwords shall be hashed using BCrypt with work factor 12.
- **Measurement**: Password storage method
- **Validation**: No plain text passwords in database
- **Scope**: All user accounts

**NFR3.2**: The system shall prevent SQL injection attacks.
- **Measurement**: Use of PreparedStatement for all database queries
- **Validation**: Security scan results
- **Scope**: All database interactions

**NFR3.3**: User sessions shall timeout after 30 minutes of inactivity.
- **Measurement**: Session timeout configuration
- **Validation**: Automatic logout after timeout
- **Scope**: All authenticated sessions

**NFR3.4**: All sensitive operations shall be logged in audit trail.
- **Measurement**: Audit log coverage
- **Required Logs**: Login attempts, sales, inventory changes, user management
- **Retention**: 90 days minimum

### NFR4: Usability Requirements

**NFR4.1**: New staff users shall be able to process a sale within 15 minutes of training.
- **Measurement**: Time to first successful sale
- **Training**: Basic system overview (10 minutes)
- **Success Criteria**: Complete sale with payment and receipt

**NFR4.2**: The interface shall be navigable using keyboard shortcuts for common operations.
- **Measurement**: Shortcut coverage for top 10 operations
- **Operations**: New sale, add product, search, print, logout
- **Documentation**: On-screen shortcut hints

**NFR4.3**: Error messages shall be clear and suggest corrective actions.
- **Measurement**: User comprehension rate > 90%
- **Test Method**: User testing with common error scenarios
- **Scope**: All user-facing error conditions

### NFR5: Maintainability Requirements

**NFR5.1**: The codebase shall have at least 80% unit test coverage for critical paths.
- **Measurement**: Line coverage percentage
- **Critical Paths**: Authentication, sales processing, inventory management
- **Tool**: JaCoCo or similar coverage tool

**NFR5.2**: The system shall follow MVC architecture with clear separation of concerns.
- **Measurement**: Architectural compliance review
- **Layers**: UI, Controller, Service, DAO, Model
- **Validation**: Code review checklist

**NFR5.3**: Database schema changes shall be managed through version-controlled migration scripts.
- **Measurement**: Migration script availability
- **Tool**: Flyway or similar migration tool
- **Scope**: All structural database changes

### NFR6: Scalability Requirements

**NFR6.1**: The system shall support database growth up to 1 million sales records.
- **Measurement**: Database performance with large datasets
- **Optimization**: Proper indexing and query optimization
- **Test Data**: 1 million sales with associated details

**NFR6.2**: Report generation shall not block user operations.
- **Measurement**: UI responsiveness during report generation
- **Implementation**: Background thread processing
- **Scope**: All report types

### NFR7: Compatibility Requirements

**NFR7.1**: The system shall run on Java 11 or higher.
- **Measurement**: Successful compilation and execution
- **Test Platforms**: Windows, Linux, macOS
- **Java Versions**: 11, 17, 21

**NFR7.2**: The system shall connect to MySQL 8.0 or higher.
- **Measurement**: Successful database operations
- **MySQL Versions**: 8.0, 8.4
- **Features**: All required triggers, procedures, and views

**NFR7.3**: The GUI shall support screen resolutions from 1024x768 to 1920x1080.
- **Measurement**: UI rendering at different resolutions
- **Aspect Ratios**: 4:3 and 16:9
- **Responsiveness**: Layout adaptation

## Database Requirements

### DR1: Schema Design

**DR1.1**: The database shall be normalized to at least 3rd Normal Form.
- **Tables**: users, products, categories, suppliers, sales, sales_details, audit_log
- **Relationships**: Proper foreign key constraints
- **Normalization**: No transitive dependencies, no partial dependencies

**DR1.2**: All tables shall have appropriate primary keys.
- **Type**: Auto-increment integers for most tables
- **Uniqueness**: Guaranteed by database engine
- **Performance**: Clustered indexes on primary keys

**DR1.3**: Foreign key relationships shall be enforced with constraints.
- **Cascade**: Appropriate cascade rules for deletions
- **Validation**: Referential integrity maintained
- **Performance**: Indexed foreign keys

### DR2: Advanced Features

**DR2.1**: Implement triggers for business logic enforcement.
- **Trigger 1**: Reduce product quantity after sale insertion
- **Trigger 2**: Prevent sale if insufficient stock
- **Trigger 3**: Log all sales to audit_log
- **Trigger 4**: Update product updated_at timestamp

**DR2.2**: Implement stored procedures for complex operations.
- **Procedure 1**: add_product(name, category_id, price, quantity, supplier_id)
- **Procedure 2**: generate_bill(sale_id)
- **Procedure 3**: get_low_stock_products(threshold)
- **Procedure 4**: get_monthly_sales_report(year, month)

**DR2.3**: Implement database views for reporting.
- **View 1**: sales_summary (date, total_amount, items_count)
- **View 2**: low_stock_products (product_id, name, current_quantity, threshold)
- **View 3**: daily_sales (sale_date, daily_total)
- **View 4**: product_performance (product_id, name, total_sold, revenue)

**DR2.4**: Implement cursors for batch processing.
- **Cursor 1**: Calculate total revenue from sales
- **Cursor 2**: Generate detailed sales report
- **Cursor 3**: Update product categories in batch
- **Cursor 4**: Process supplier performance analysis

### DR3: Performance Optimization

**DR3.1**: Create indexes on frequently queried columns.
- **Index 1**: products(name) for search operations
- **Index 2**: sales(sale_date) for date-based queries
- **Index 3**: sales_details(sale_id, product_id) for join performance
- **Index 4**: users(username) for authentication

**DR3.2**: Implement appropriate data types for all columns.
- **Numeric**: DECIMAL for prices, INT for quantities
- **Strings**: VARCHAR with appropriate lengths
- **Dates**: DATE or DATETIME as needed
- **Booleans**: TINYINT(1) or ENUM

## Interface Requirements

### IR1: User Interface Components

**IR1.1**: Login Screen Components
- JTextField for username
- JPasswordField for password  
- JButton for login
- JLabel for error messages
- JCheckBox for "Remember username"

**IR1.2**: Dashboard Components
- JMenuBar with navigation menu
- JPanel with card layout for screen switching
- JTable for data display
- JButton for common actions
- JLabel for status information

**IR1.3**: Product Management Components
- JTable with product list
- JTextField for search
- JComboBox for category filter
- JButton for add/edit/delete
- JSpinner for quantity inputs

**IR1.4**: Billing Screen Components
- JTable for cart items
- JTextField for product search
- JLabel for running total
- JTextField for payment amount
- JButton for complete sale

### IR2: Navigation Requirements

**IR2.1**: The application shall use CardLayout for screen management.
- **Implementation**: One main JFrame with CardLayout
- **Screens**: Login, Dashboard, Product Management, Billing, Reports
- **Transitions**: Smooth switching between screens

**IR2.2**: Role-based menu visibility.
- **ADMIN Menu**: All options including user management
- **STAFF Menu**: Sales, product search, basic reports
- **Implementation**: Dynamic menu generation based on role

### IR3: Data Display Requirements

**IR3.1**: JTable shall be used for tabular data display.
- **Features**: Sorting, filtering, selection
- **Performance**: Virtual tables for large datasets
- **Customization**: Column widths, cell renderers

**IR3.2**: Real-time data updates.
- **Cart**: Immediate total calculation
- **Stock**: Current quantity display
- **Validation**: Immediate feedback on invalid inputs

## Integration Requirements

### INTR1: Database Integration

**INTR1.1**: JDBC connection with connection pooling.
- **Pool Implementation**: HikariCP
- **Configuration**: External properties file
- **Management**: Proper connection lifecycle

**INTR1.2**: Transaction management.
- **Scope**: Complete sales as single transactions
- **Isolation**: READ_COMMITTED or higher
- **Rollback**: Automatic on failure

### INTR2: File System Integration

**INTR2.1**: Bill export to text files.
- **Directory**: bills/ relative to application
- **Format**: Plain text with fixed-width columns
- **Encoding**: UTF-8

**INTR2.2**: Configuration file management.
- **File**: application.properties
- **Content**: Database connection, application settings
- **Location**: Configurable (classpath or external)

## Quality Attributes

### QA1: Testability

**QA1.1**: The system shall support unit testing with mocked dependencies.
- **Framework**: JUnit 5
- **Mocking**: Mockito
- **Coverage**: Critical paths > 80%

**QA1.2**: The system shall support integration testing with test database.
- **Database**: H2 or TestContainers
- **Setup**: Automated test data population
- **Cleanup**: Isolated test execution

### QA2: Deployability

**QA2.1**: The system shall be packaged as executable JAR file.
- **Packaging**: Maven Shade plugin or similar
- **Dependencies**: Included in JAR or separate lib directory
- **Entry Point**: Main class with proper manifest

**QA2.2**: Database setup shall be automated.
- **Scripts**: SQL scripts for schema creation
- **Data**: Sample data for testing
- **Migration**: Versioned schema updates

### QA3: Documentation

**QA3.1**: Code shall include Javadoc comments for public APIs.
- **Classes**: Purpose and usage
- **Methods**: Parameters, return values, exceptions
- **Fields**: Purpose and constraints

**QA3.2**: User documentation shall be provided.
- **Manual**: Step-by-step user guide
- **Training**: Quick reference card
- **Troubleshooting**: Common issues and solutions

## Constraints

### C1: Technical Constraints

**C1.1**: The system must use Java Swing for GUI (specified requirement).
- **Rationale**: User requirement
- **Implication**: Desktop application, not web-based
- **Alternative**: JavaFX not allowed

**C1.2**: The system must use MySQL database (specified requirement).
- **Rationale**: User requirement
- **Implication**: MySQL-specific features (triggers, procedures)
- **Alternative**: No other database systems

**C1.3**: The system must use JDBC for database access (specified requirement).
- **Rationale**: User requirement
- **Implication**: Direct SQL, no ORM frameworks
- **Alternative**: No JPA/Hibernate

### C2: Business Constraints

**C2.1**: The system must be deployable on standard Windows/Linux desktops.
- **Rationale**: Target environment
- **Implication**: No server infrastructure required
- **Installation**: Simple setup process

**C2.2**: The system must support single-location operations initially.
- **Rationale**: Initial deployment scope
- **Implication**: No multi-branch or cloud features required
- **Scalability**: Can be enhanced later

## Assumptions

### A1: Environmental Assumptions

**A1.1**: Java Runtime Environment (JRE) 11+ is available on target machines.
- **Impact**: Installation requires JRE if not present
- **Mitigation**: Provide JRE bundling option or installer

**A1.2**: MySQL Server 8.0+ is available and accessible.
- **Impact**: Database setup required
- **Mitigation**: Provide installation and configuration guide

**A1.3**: Network connectivity between application and database is stable.
- **Impact**: Performance depends on network quality
- **Mitigation**: Local database installation recommended

### A2: Usage Assumptions

**A2.1**: Maximum of 50 concurrent users during peak hours.
- **Impact**: Design for this concurrency level
- **Mitigation**: Connection pooling and query optimization

**A2.2**: Average sale contains 5-10 items.
- **Impact**: Transaction design and performance tuning
- **Mitigation**: Optimize for typical use case

**A2.3**: Product catalog size: 1,000-5,000 products.
- **Impact**: Search and display performance
- **Mitigation**: Efficient indexing and pagination

## Dependencies

### D1: External Dependencies

**D1.1**: MySQL Connector/J 8.0+
- **Purpose**: JDBC driver for MySQL
- **Version**: 8.0.33 or higher
- **License**: GPLv2

**D1.2**: HikariCP 4.0+
- **Purpose**: Database connection pooling
- **Version**: 4.0.3 or higher
- **License**: Apache 2.0

**D1.3**: JUnit 5 & Mockito (development/test)
- **Purpose**: Unit testing framework
- **Version**: JUnit 5.8+, Mockito 4.0+
- **License**: EPL 2.0 / MIT

### D2: Internal Dependencies

**D2.1**: Java Swing Framework
- **Purpose**: GUI implementation
- **Version**: Built into Java 11+
- **Note**: No external dependency

**D2.2**: Java JDBC API
- **Purpose**: Database access
- **Version**: Built into Java 11+
- **Note**: No external dependency

## Acceptance Criteria Summary

### Must Have (Phase 1)
- User authentication with ADMIN/STAFF roles
- Product CRUD operations with validation
- Sales processing with real-time inventory update
- Bill generation and export to text files
- Basic reporting (daily sales, low stock)
- Database triggers for stock management
- MySQL stored procedures for key operations

### Should Have (Phase 2)
- Advanced reporting with charts
- Supplier management
- Customer management
- Discount and promotion handling
- Barcode scanning integration
- Email notification for low stock

### Could Have (Future)
- Multi-branch support
- Cloud backup integration
- Mobile companion app
- Advanced analytics dashboard
- API for third-party integration
- Inventory forecasting