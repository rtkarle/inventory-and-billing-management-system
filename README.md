# Inventory and Billing Management System - Phase 2

## Java Backend (Model & DAO Layer) Implementation

This repository contains the Phase 2 implementation of the Inventory and Billing Management System, focusing on the Java backend model and DAO layer.

## Project Structure

```
src/main/java/com/inventory/
├── db/
│   └── DBConnection.java              # Database connection manager with HikariCP
├── model/
│   ├── User.java                      # User model with authentication
│   ├── Product.java                   # Product model with inventory tracking
│   ├── Category.java                  # Category model for product categorization
│   ├── Supplier.java                  # Supplier model
│   ├── Sale.java                      # Sale transaction model
│   ├── SaleItem.java                  # Sale item model
│   └── exceptions/
│       ├── InventoryException.java     # Base exception
│       ├── AuthenticationException.java
│       ├── ValidationException.java
│       ├── ProductNotFoundException.java
│       ├── InsufficientStockException.java
│       └── SaleNotFoundException.java
└── dao/
    ├── UserDAO.java                   # User DAO interface
    ├── UserDAOImpl.java               # User DAO implementation
    ├── ProductDAO.java                # Product DAO interface
    ├── ProductDAOImpl.java            # Product DAO implementation
    ├── CategoryDAO.java               # Category DAO interface
    ├── CategoryDAOImpl.java           # Category DAO implementation
    ├── SupplierDAO.java               # Supplier DAO interface
    ├── SupplierDAOImpl.java           # Supplier DAO implementation
    ├── SalesDAO.java                  # Sales DAO interface
    └── SalesDAOImpl.java             # Sales DAO implementation

src/main/resources/
└── application.properties            # Database configuration

src/test/java/com/inventory/
├── model/
│   ├── UserTest.java                 # Unit tests for User model
│   └── ProductTest.java              # Unit tests for Product model
└── db/
    └── DBConnectionTest.java         # Unit tests for DBConnection
```

## Features Implemented

### Task 2.1: Database Connection Manager
- **DBConnection.java**: Singleton class with HikariCP connection pooling
- Connection lifecycle management with proper error handling
- Connection testing and recovery mechanisms
- External configuration via `application.properties`
- Connection pool statistics monitoring

### Task 2.2: Model Classes
- **User**: Authentication and role management (ADMIN/STAFF)
- **Product**: Inventory tracking with pricing and stock validation
- **Category**: Product categorization
- **Supplier**: Supplier information management
- **Sale & SaleItem**: Sales transaction processing
- All models include:
  - Comprehensive validation methods
  - Proper getters/setters
  - toString(), equals(), and hashCode() implementations
  - Business logic methods (e.g., isLowStock(), calculateTotal())

### Task 2.3: DAO Interfaces and Implementations
- **UserDAO**: CRUD operations for user management
- **ProductDAO**: Product inventory management with search capabilities
- **CategoryDAO**: Category management
- **SupplierDAO**: Supplier operations
- **SalesDAO**: Sales processing and reporting
- All DAOs use PreparedStatement for SQL injection prevention
- Proper exception handling with custom exception hierarchy

### Task 2.4: Exception Classes
- Custom exception hierarchy extending `InventoryException`
- Specific exceptions for common error scenarios
- Proper exception chaining and messaging

## Technical Details

### Database Configuration
The system uses MySQL 8.0+ with the following configuration:
- Connection pooling via HikariCP
- Prepared statement caching for performance
- Connection timeout and idle timeout management
- Automatic connection testing

### Validation Rules
- **User**: Username (3-50 chars, alphanumeric), Password (BCrypt hash), Role (ADMIN/STAFF)
- **Product**: Name (1-100 chars), Price (non-negative), Quantity (non-negative)
- **Category**: Name (1-50 chars, non-empty)
- **Supplier**: Name and Contact (1-100 chars, non-empty)
- **Sale**: Bill number format (BILL-YYYYMMDD-XXXX), Positive total amount

### Testing
- Unit tests for model validation logic
- Test coverage for critical validation scenarios
- Mock database connections for DAO testing (in future phases)

## Dependencies

### Core Dependencies
- Java 11+
- MySQL Connector/J 8.0.33
- HikariCP 5.0.1 (Connection pooling)

### Testing Dependencies
- JUnit 5.9.2
- Mockito 5.3.1 (for future DAO testing)

### Logging
- SLF4J 2.0.9
- Log4j 2.20.0

## Build and Run

### Prerequisites
1. Java 11 or higher
2. MySQL 8.0 or higher
3. Maven 3.6 or higher

### Database Setup
1. Create database: `CREATE DATABASE inventory_db;`
2. Run SQL scripts from the `database/` directory:
   - `01_schema_creation.sql`
   - `02_triggers.sql`
   - `03_stored_procedures.sql`
   - `04_views.sql`
   - `05_cursors.sql`
   - `06_sample_data.sql`

### Configuration
Update `src/main/resources/application.properties` with your database credentials:
```properties
db.url=jdbc:mysql://localhost:3306/inventory_db
db.username=your_username
db.password=your_password
```

### Build Project
```bash
mvn clean compile
```

### Run Tests
```bash
mvn test
```

### Run Demo Application
```bash
mvn compile exec:java -Dexec.mainClass="com.inventory.Main"
```

## Design Patterns Used

1. **Singleton Pattern**: DBConnection for single instance of connection pool
2. **DAO Pattern**: Data Access Object pattern for database operations
3. **Factory Pattern**: DAO implementations with dependency injection support
4. **Strategy Pattern**: Different validation strategies for different models
5. **Template Method Pattern**: Common database operation patterns in DAOs

## Next Steps (Phase 3)

This implementation provides the foundation for the next phases:

1. **Service Layer**: Business logic implementation
2. **Authentication Service**: BCrypt password hashing, session management
3. **Product Management Service**: Advanced inventory operations
4. **Sales Service**: Transaction processing with atomic operations
5. **Reporting Service**: Advanced reporting capabilities

## Compliance with Requirements

### Functional Requirements Met
- FR1.1: User authentication model ready
- FR2.1: Product CRUD operations via DAO
- FR2.2: Real-time inventory tracking
- FR3.1: Sales transaction model
- FR3.2: Bill number format validation
- FR6.1: Database triggers (implemented in Phase 1)

### Non-Functional Requirements Addressed
- NFR3.1: Password hashing ready (BCrypt)
- NFR3.2: SQL injection prevention via PreparedStatement
- NFR5.1: Unit test coverage for critical paths
- NFR5.2: MVC architecture with clear separation

## Notes

1. The database implementation (Phase 1) is complete and available in the `database/` directory
2. This phase focuses on compile-time correctness and design validation
3. Integration testing with actual database will be in Phase 6
4. Property-based testing will be implemented in Phase 6.5
5. The GUI layer (Java Swing) will be implemented in Phase 4