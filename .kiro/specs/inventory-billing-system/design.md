# Design Document: Inventory and Billing Management System

## Overview

The Inventory and Billing Management System is a comprehensive production-level application that manages product inventory, sales transactions, and billing operations. The system follows a modular architecture with clear separation of concerns: MySQL database for data persistence, Java backend with JDBC for business logic, and Java Swing for the user interface. The system implements role-based access control, real-time inventory tracking, automated billing, and comprehensive reporting capabilities.

The system is designed to handle concurrent operations in a retail or warehouse environment, ensuring data integrity through database constraints, triggers, and proper transaction management. The architecture follows MVC (Model-View-Controller) pattern with DAO (Data Access Object) layer for database operations.

## Architecture

```mermaid
graph TD
    A[Java Swing GUI] --> B[Controller Layer]
    B --> C[Service Layer]
    C --> D[DAO Layer]
    D --> E[JDBC Connection]
    E --> F[MySQL Database]
    
    F --> G[Triggers & Procedures]
    F --> H[Views & Cursors]
    F --> I[Constraints & Indexes]
    
    B --> J[Model Classes]
    C --> K[Business Logic]
    D --> L[Data Access]
    
    subgraph "Database Schema"
        M[users]
        N[products]
        O[categories]
        P[suppliers]
        Q[sales]
        R[sales_details]
        S[audit_log]
    end
```

## Sequence Diagrams

### User Authentication Flow

```mermaid
sequenceDiagram
    participant U as User
    participant GUI as Login Screen
    participant C as Controller
    participant S as AuthService
    participant D as UserDAO
    participant DB as Database
    
    U->>GUI: Enter credentials
    GUI->>C: Submit login
    C->>S: authenticate(username, password)
    S->>D: getUserByUsername(username)
    D->>DB: SELECT * FROM users WHERE username=?
    DB-->>D: User data
    D-->>S: User object
    S->>S: validate password hash
    S-->>C: Authentication result
    C-->>GUI: Show dashboard/error
    GUI-->>U: Display result
```

### Sales Transaction Flow

```mermaid
sequenceDiagram
    participant U as Cashier
    participant GUI as Billing Screen
    participant C as SalesController
    participant S as SalesService
    participant D as SalesDAO
    participant P as ProductDAO
    participant DB as Database
    
    U->>GUI: Add products to cart
    GUI->>C: Add product to sale
    C->>P: getProductById(productId)
    P->>DB: SELECT quantity FROM products WHERE id=?
    DB-->>P: Current stock
    P-->>C: Product with stock info
    C->>S: validateStock(productId, quantity)
    S->>S: Check if stock >= quantity
    S-->>C: Validation result
    C-->>GUI: Update cart display
    
    U->>GUI: Complete sale
    GUI->>C: processSale(saleData)
    C->>S: createSale(saleData)
    S->>DB: BEGIN TRANSACTION
    S->>D: createSale(sale)
    D->>DB: INSERT INTO sales
    S->>D: createSaleDetails(items)
    D->>DB: INSERT INTO sales_details
    S->>P: updateProductStock(productId, -quantity)
    P->>DB: UPDATE products SET quantity=?
    S->>DB: COMMIT
    S-->>C: Sale result with bill
    C-->>GUI: Show bill receipt
    GUI-->>U: Print/export bill
```

## Components and Interfaces

### Component 1: Database Connection Manager

**Purpose**: Manages database connections using connection pooling for efficient resource utilization.

**Interface**:
```java
public interface DBConnection {
    Connection getConnection() throws SQLException;
    void closeConnection(Connection conn);
    void closeAllConnections();
    boolean testConnection();
}
```

**Responsibilities**:
- Establish and maintain database connections
- Implement connection pooling for performance
- Handle connection errors and retries
- Provide connection testing capability

### Component 2: Authentication Service

**Purpose**: Handles user authentication and authorization with role-based access control.

**Interface**:
```java
public interface AuthService {
    User authenticate(String username, String password) throws AuthenticationException;
    boolean hasPermission(User user, String permission);
    void changePassword(User user, String oldPassword, String newPassword) throws AuthenticationException;
    List<String> getUserRoles(User user);
}
```

**Responsibilities**:
- Validate user credentials against database
- Manage user sessions
- Check role-based permissions
- Handle password changes securely

### Component 3: Product Management Service

**Purpose**: Manages product inventory including CRUD operations, stock tracking, and low stock alerts.

**Interface**:
```java
public interface ProductService {
    Product addProduct(Product product) throws ValidationException;
    Product updateProduct(Product product) throws ValidationException;
    boolean deleteProduct(int productId) throws ProductInUseException;
    List<Product> getAllProducts();
    List<Product> searchProducts(String query, String category);
    List<Product> getLowStockProducts(int threshold);
    boolean updateStock(int productId, int quantityChange) throws InsufficientStockException;
    Product getProductById(int productId) throws ProductNotFoundException;
}
```

**Responsibilities**:
- Manage product catalog
- Track inventory levels
- Handle stock updates with validation
- Provide search and filtering capabilities
- Generate low stock alerts

### Component 4: Sales Service

**Purpose**: Processes sales transactions, manages billing, and handles inventory updates.

**Interface**:
```java
public interface SalesService {
    Sale createSale(SaleRequest request) throws InsufficientStockException, ValidationException;
    Sale getSaleById(int saleId) throws SaleNotFoundException;
    List<Sale> getSalesByDateRange(Date startDate, Date endDate);
    List<Sale> getSalesByUser(int userId);
    Bill generateBill(int saleId) throws SaleNotFoundException;
    boolean exportBillToFile(int saleId, String filePath) throws IOException;
    SalesReport getDailyReport(Date date);
    SalesReport getMonthlyReport(int year, int month);
}
```

**Responsibilities**:
- Process complete sales transactions
- Generate bills and receipts
- Update inventory through database triggers
- Generate sales reports
- Export bills to files

## Data Models

### Model 1: User

```java
public class User {
    private int id;
    private String username;
    private String passwordHash; // Hashed password
    private String role; // "ADMIN", "STAFF"
    private Date createdAt;
    private Date lastLogin;
    
    // Getters and setters
    // Validation methods
    // toString, equals, hashCode
}
```

**Validation Rules**:
- Username must be 3-50 characters, alphanumeric
- Password must be hashed using BCrypt
- Role must be either "ADMIN" or "STAFF"
- ID must be positive integer

### Model 2: Product

```java
public class Product {
    private int id;
    private String name;
    private int categoryId;
    private BigDecimal price;
    private int quantity;
    private int supplierId;
    private Date createdAt;
    private Date updatedAt;
    
    // Getters and setters
    // Business methods: isLowStock(), getTotalValue()
    // toString, equals, hashCode
}
```

**Validation Rules**:
- Name must be 1-100 characters
- Price must be positive BigDecimal
- Quantity must be non-negative integer
- Category ID and Supplier ID must reference existing records

### Model 3: Sale

```java
public class Sale {
    private int id;
    private int userId;
    private BigDecimal totalAmount;
    private Date saleDate;
    private String billNumber; // Auto-generated format: BILL-YYYYMMDD-XXXX
    private List<SaleItem> items;
    
    // Getters and setters
    // Business methods: calculateTotal(), addItem()
    // toString, equals, hashCode
}

public class SaleItem {
    private int id;
    private int saleId;
    private int productId;
    private int quantity;
    private BigDecimal price; // Price at time of sale
    private BigDecimal subtotal;
    
    // Getters and setters
    // Business method: calculateSubtotal()
}
```

**Validation Rules**:
- Total amount must equal sum of item subtotals
- Sale date cannot be in the future
- Bill number must follow format pattern
- Each item must have positive quantity and price

## Algorithmic Pseudocode

### Main Sales Processing Algorithm

```java
ALGORITHM processSale(saleRequest)
INPUT: saleRequest of type SaleRequest
OUTPUT: sale of type Sale
PRECONDITION: saleRequest != null AND saleRequest.items != empty
POSTCONDITION: sale != null AND sale.id > 0 AND inventory updated correctly

BEGIN
    // Step 1: Validate input
    IF NOT validateSaleRequest(saleRequest) THEN
        THROW ValidationException("Invalid sale request")
    END IF
    
    // Step 2: Check stock availability for all items
    FOR EACH item IN saleRequest.items DO
        product ← productDAO.getProductById(item.productId)
        IF product.quantity < item.quantity THEN
            THROW InsufficientStockException("Insufficient stock for product: " + product.name)
        END IF
    END FOR
    
    // Step 3: Begin database transaction
    connection ← dbConnection.getConnection()
    connection.setAutoCommit(false)
    
    TRY
        // Step 4: Create sale record
        sale ← new Sale()
        sale.setUserId(saleRequest.userId)
        sale.setSaleDate(new Date())
        sale.setBillNumber(generateBillNumber())
        
        saleId ← salesDAO.createSale(connection, sale)
        sale.setId(saleId)
        
        // Step 5: Create sale items and update inventory
        totalAmount ← BigDecimal.ZERO
        
        FOR EACH item IN saleRequest.items DO
            // Create sale detail
            saleItem ← new SaleItem()
            saleItem.setSaleId(saleId)
            saleItem.setProductId(item.productId)
            saleItem.setQuantity(item.quantity)
            saleItem.setPrice(item.price)
            saleItem.setSubtotal(item.price.multiply(new BigDecimal(item.quantity)))
            
            salesDAO.createSaleItem(connection, saleItem)
            totalAmount ← totalAmount.add(saleItem.getSubtotal())
            
            // Update product stock (triggers will handle this automatically)
            productDAO.updateStock(connection, item.productId, -item.quantity)
        END FOR
        
        // Step 6: Update sale total
        sale.setTotalAmount(totalAmount)
        salesDAO.updateSaleTotal(connection, saleId, totalAmount)
        
        // Step 7: Commit transaction
        connection.commit()
        
        // Step 8: Generate bill
        bill ← generateBill(saleId)
        sale.setBill(bill)
        
        RETURN sale
        
    CATCH Exception e
        // Rollback on any error
        connection.rollback()
        THROW new SalesException("Sale processing failed: " + e.getMessage(), e)
    FINALLY
        connection.setAutoCommit(true)
        dbConnection.closeConnection(connection)
    END TRY
END
```

**Preconditions**:
- saleRequest is validated and contains at least one item
- User is authenticated and authorized to make sales
- Database connection is available

**Postconditions**:
- Sale record is created in database
- Inventory quantities are updated
- Bill is generated with unique number
- Transaction is atomic (all or nothing)

**Loop Invariants**:
- For each iteration: totalAmount = sum of all processed items' subtotals
- For each iteration: all previously processed items have valid stock updates

### Product Stock Validation Algorithm

```java
ALGORITHM validateStockAvailability(productId, requestedQuantity)
INPUT: productId of type int, requestedQuantity of type int
OUTPUT: isValid of type boolean
PRECONDITION: productId > 0 AND requestedQuantity > 0
POSTCONDITION: isValid = true IFF current stock >= requestedQuantity

BEGIN
    // Get current stock from database
    product ← productDAO.getProductById(productId)
    
    IF product = null THEN
        RETURN false
    END IF
    
    currentStock ← product.getQuantity()
    
    // Check if sufficient stock exists
    IF currentStock >= requestedQuantity THEN
        RETURN true
    ELSE
        RETURN false
    END IF
END
```

**Preconditions**:
- productId refers to an existing product
- requestedQuantity is positive integer

**Postconditions**:
- Returns true if and only if sufficient stock exists
- No side effects on database

## Key Functions with Formal Specifications

### Function 1: authenticateUser()

```java
public User authenticateUser(String username, String password) throws AuthenticationException
```

**Preconditions:**
- `username` is non-null and non-empty string
- `password` is non-null and non-empty string
- Database connection is available
- Users table exists and is accessible

**Postconditions:**
- Returns `User` object if authentication succeeds
- Throws `AuthenticationException` if authentication fails
- Updates `lastLogin` timestamp for successful authentications
- No password is stored in plain text

**Loop Invariants:** N/A (no loops in this function)

### Function 2: generateBillNumber()

```java
public String generateBillNumber() throws DatabaseException
```

**Preconditions:**
- Database connection is available
- Sales table exists
- System date is correctly set

**Postconditions:**
- Returns unique bill number in format "BILL-YYYYMMDD-XXXX"
- XXXX is sequential number for the day
- Bill number is guaranteed unique for the system
- Updates sequence counter in database

**Implementation Details:**
```java
// Uses database sequence or max(id) approach
// Format: BILL-20231215-0001
// Thread-safe implementation required
```

### Function 3: updateProductStock()

```java
public boolean updateProductStock(int productId, int quantityChange) 
    throws ProductNotFoundException, InsufficientStockException
```

**Preconditions:**
- `productId` refers to existing product
- `quantityChange` can be positive (restock) or negative (sale)
- Database connection is available
- Products table has proper constraints

**Postconditions:**
- Returns `true` if update successful
- Throws `ProductNotFoundException` if product doesn't exist
- Throws `InsufficientStockException` if resulting quantity would be negative
- Updates `updatedAt` timestamp
- Triggers audit logging

**Loop Invariants:** N/A

## Example Usage

```java
// Example 1: User authentication
AuthService authService = new AuthServiceImpl();
try {
    User user = authService.authenticate("admin", "password123");
    if (user.getRole().equals("ADMIN")) {
        // Show admin dashboard
        AdminDashboard dashboard = new AdminDashboard(user);
        dashboard.show();
    }
} catch (AuthenticationException e) {
    JOptionPane.showMessageDialog(null, "Login failed: " + e.getMessage());
}

// Example 2: Product management
ProductService productService = new ProductServiceImpl();
Product newProduct = new Product();
newProduct.setName("Laptop Dell XPS 15");
newProduct.setCategoryId(1); // Electronics
newProduct.setPrice(new BigDecimal("1299.99"));
newProduct.setQuantity(10);
newProduct.setSupplierId(5);

try {
    Product created = productService.addProduct(newProduct);
    System.out.println("Product added with ID: " + created.getId());
} catch (ValidationException e) {
    System.out.println("Validation error: " + e.getMessage());
}

// Example 3: Sales processing
SalesService salesService = new SalesServiceImpl();
SaleRequest request = new SaleRequest();
request.setUserId(currentUser.getId());

List<SaleItemRequest> items = new ArrayList<>();
items.add(new SaleItemRequest(101, 2, new BigDecimal("29.99"))); // Product ID 101, quantity 2
items.add(new SaleItemRequest(205, 1, new BigDecimal("499.99"))); // Product ID 205, quantity 1
request.setItems(items);

try {
    Sale sale = salesService.createSale(request);
    Bill bill = salesService.generateBill(sale.getId());
    
    // Display bill
    BillPrinter printer = new BillPrinter();
    printer.print(bill);
    
    // Export to file
    salesService.exportBillToFile(sale.getId(), "bills/bill_" + sale.getBillNumber() + ".txt");
    
} catch (InsufficientStockException e) {
    JOptionPane.showMessageDialog(null, "Stock issue: " + e.getMessage());
} catch (ValidationException e) {
    JOptionPane.showMessageDialog(null, "Validation error: " + e.getMessage());
}
```

## Correctness Properties

### Property 1: Inventory Conservation
For all products p in the system, the total quantity sold plus current stock equals initial stock plus total restocked.

**Formal Specification:**
```
∀ p ∈ Products:
    initial_quantity(p) + Σ_{r ∈ restocks(p)} r.quantity = 
    current_quantity(p) + Σ_{s ∈ sales(p)} s.quantity
```

**Test Strategy:** Property-based testing with random sequences of sales and restocks.

### Property 2: Bill Number Uniqueness
All bill numbers generated by the system are unique across time and space.

**Formal Specification:**
```
∀ b1, b2 ∈ Bills: b1 ≠ b2 ⇒ b1.billNumber ≠ b2.billNumber
```

**Test Strategy:** Concurrent test with multiple threads generating bills simultaneously.

### Property 3: Transaction Atomicity
Sales transactions are atomic - either all operations succeed or none do.

**Formal Specification:**
```
∀ sale ∈ Sales:
    (sale.completed = true) ⇒ 
    (∀ item ∈ sale.items: inventory_updated(item) = true) ∧
    (bill_generated(sale) = true) ∧
    (audit_logged(sale) = true)
```

**Test Strategy:** Inject failures at different points in transaction and verify rollback.

### Property 4: Role-Based Access Control
Users can only perform operations permitted by their role.

**Formal Specification:**
```
∀ u ∈ Users, ∀ op ∈ Operations:
    can_perform(u, op) = true IFF op ∈ permissions(u.role)
```

**Test Strategy:** Test each role with all operations, verify unauthorized access is denied.

## Error Handling

### Error Scenario 1: Insufficient Stock During Sale

**Condition**: Customer attempts to purchase more quantity than available in inventory.

**Response**: 
- Transaction is rolled back
- User receives clear error message indicating which products are out of stock
- System suggests alternative products if available
- Audit log records the failed attempt

**Recovery**:
- No changes to inventory
- Cart remains with available items
- User can adjust quantities or remove out-of-stock items

### Error Scenario 2: Database Connection Failure

**Condition**: Database becomes unavailable during critical operation.

**Response**:
- Operation fails with appropriate exception
- User receives "System temporarily unavailable" message
- All pending transactions are rolled back
- Connection pool marks connections as invalid

**Recovery**:
- Automatic retry with exponential backoff
- Fallback to cached data if available
- System enters read-only mode until connection restored
- Admin alert triggered

### Error Scenario 3: Concurrent Modification Conflict

**Condition**: Two users attempt to modify the same product simultaneously.

**Response**:
- Later transaction fails with optimistic locking exception
- User receives "Data has been modified by another user" message
- Shows current values and allows user to review changes

**Recovery**:
- Refresh data from database
- Allow user to re-apply their changes
- Implement versioning or timestamp-based conflict resolution

## Testing Strategy

### Unit Testing Approach

**Framework**: JUnit 5 with Mockito for mocking
**Coverage Goal**: 80% line coverage, 100% for critical paths

**Key Test Cases**:
1. **Authentication Tests**: Valid/invalid credentials, locked accounts, password expiration
2. **Product Service Tests**: CRUD operations, stock validation, search functionality
3. **Sales Service Tests**: Complete sale flow, partial failures, concurrent sales
4. **Validation Tests**: Input validation for all user inputs
5. **DAO Tests**: Database operations with in-memory H2 database

**Mock Strategy**:
- Mock database layer for service tests
- Use in-memory database for integration tests
- Mock external dependencies (file system, printers)

### Property-Based Testing Approach

**Property Test Library**: jqwik for Java

**Key Properties to Test**:
1. **Inventory Conservation Property**: Random sequences of sales and restocks
2. **Bill Uniqueness Property**: Concurrent bill generation
3. **Transaction Atomicity**: Random failures during sale processing
4. **Role Permissions**: All role-operation combinations

**Test Data Generation**:
- Generate random product catalogs
- Random user roles and permissions
- Random sale transactions with valid/invalid data

### Integration Testing Approach

**Database**: Test container with MySQL
**GUI**: Use AssertJ Swing for GUI testing

**Integration Test Scenarios**:
1. **End-to-End Sale**: Complete flow from login to bill generation
2. **Concurrent Operations**: Multiple users performing simultaneous operations
3. **Error Recovery**: Simulate failures and verify recovery
4. **Performance Testing**: Load testing with simulated concurrent users

**Test Environment**:
- Isolated test database
- Clean state for each test
- Real database triggers and procedures

## Performance Considerations

### Database Optimization
- **Indexing**: Create indexes on frequently queried columns (product name, sale date, user_id)
- **Query Optimization**: Use EXPLAIN to analyze slow queries
- **Connection Pooling**: Use HikariCP for efficient connection management
- **Caching**: Implement Redis cache for frequently accessed product data

### Application Performance
- **Lazy Loading**: Load related data only when needed
- **Batch Operations**: Use batch inserts for sale items
- **Pagination**: Implement pagination for product lists and sales history
- **Background Processing**: Move report generation to background threads

### GUI Responsiveness
- **SwingWorker**: Use for long-running operations to keep UI responsive
- **Progress Indicators**: Show progress for export operations
- **Data Virtualization**: Virtual tables for large datasets

### Scalability Considerations
- **Stateless Design**: Services should be stateless for horizontal scaling
- **Database Sharding**: Potential for sharding by date or category
- **Load Balancing**: Multiple application instances behind load balancer

## Security Considerations

### Authentication & Authorization
- **Password Hashing**: Use BCrypt with appropriate work factor
- **Session Management**: Secure session handling with timeout
- **Role-Based Access**: Strict enforcement of role permissions
- **Least Privilege**: Users have minimum necessary permissions

### Data Protection
- **SQL Injection Prevention**: Use PreparedStatement exclusively
- **Input Validation**: Validate all user inputs server-side
- **Sensitive Data**: Encrypt sensitive data at rest
- **Audit Logging**: Complete audit trail for all operations

### Application Security
- **Secure Communication**: Use TLS for database connections if remote
- **Error Handling**: Generic error messages to avoid information leakage
- **Resource Protection**: Limit file system access to necessary directories
- **Dependency Security**: Regular updates for security patches

### Compliance Requirements
- **Data Retention**: Implement data retention policies for audit logs
- **Privacy**: Anonymize personal data where possible
- **Backup Security**: Secure backup files with encryption

## Dependencies

### Core Dependencies
- **Java**: JDK 11 or higher
- **MySQL**: MySQL 8.0 or higher
- **JDBC Driver**: mysql-connector-java 8.0+
- **Swing**: Built-in Java Swing (no external dependencies)

### Optional Dependencies
- **Connection Pooling**: HikariCP 4.0+
- **Logging**: Log4j 2 or SLF4J
- **Testing**: JUnit 5, Mockito, jqwik, TestContainers
- **Build Tool**: Maven or Gradle

### Development Tools
- **IDE**: IntelliJ IDEA or Eclipse with WindowBuilder
- **Database Client**: MySQL Workbench or DBeaver
- **Version Control**: Git
- **CI/CD**: Jenkins or GitHub Actions

### System Requirements
- **Operating System**: Windows, Linux, or macOS
- **Memory**: Minimum 2GB RAM, 4GB recommended
- **Storage**: 500MB for application + database
- **Display**: 1024x768 minimum resolution