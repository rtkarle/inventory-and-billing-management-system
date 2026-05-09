# INVENTORY AND BILLING MANAGEMENT SYSTEM
## Mini Project Report with Enhanced Diagrams

---

**Sanjivani Rural Educational Society's**  
**SANJIVANI COLLEGE OF ENGINEERING**  
(An Autonomous Institution)  
Kopargaon – 423 603, Maharashtra

---

## SYSTEM ARCHITECTURE DIAGRAM

```
┌─────────────────────────────────────────────────────────────────┐
│                     PRESENTATION LAYER (GUI)                     │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐          │
│  │ Login Screen │  │  Dashboard   │  │   Billing    │          │
│  └──────────────┘  └──────────────┘  └──────────────┘          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐          │
│  │   Products   │  │   Reports    │  │   Settings   │          │
│  └──────────────┘  └──────────────┘  └──────────────┘          │
└─────────────────────────────────────────────────────────────────┘
                              ↕
┌─────────────────────────────────────────────────────────────────┐
│                      SERVICE LAYER (Business Logic)              │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐          │
│  │ AuthService  │  │ProductService│  │ SalesService │          │
│  └──────────────┘  └──────────────┘  └──────────────┘          │
│  ┌──────────────┐                                               │
│  │ReportService │                                               │
│  └──────────────┘                                               │
└─────────────────────────────────────────────────────────────────┘
                              ↕
┌─────────────────────────────────────────────────────────────────┐
│                      DAO LAYER (Data Access)                     │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐          │
│  │   UserDAO    │  │  ProductDAO  │  │   SalesDAO   │          │
│  └──────────────┘  └──────────────┘  └──────────────┘          │
│  ┌──────────────┐  ┌──────────────┐                            │
│  │ CategoryDAO  │  │ SupplierDAO  │                            │
│  └──────────────┘  └──────────────┘                            │
└─────────────────────────────────────────────────────────────────┘
                              ↕
┌─────────────────────────────────────────────────────────────────┐
│                    DATABASE CONNECTION POOL                      │
│                         (HikariCP)                               │
└─────────────────────────────────────────────────────────────────┘
                              ↕
┌─────────────────────────────────────────────────────────────────┐
│                      MySQL DATABASE                              │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐          │
│  │  users   │ │ products │ │categories│ │suppliers │          │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘          │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐                       │
│  │  sales   │ │sales_det │ │audit_log │                       │
│  └──────────┘ └──────────┘ └──────────┘                       │
│                                                                  │
│  Triggers | Stored Procedures | Views | Cursors                │
└─────────────────────────────────────────────────────────────────┘
```

## DATABASE SCHEMA DIAGRAM

```
┌─────────────────────────┐
│        users            │
├─────────────────────────┤
│ PK  id (INT)            │
│     username (VARCHAR)  │
│     password_hash       │
│     role (ENUM)         │
│     created_at          │
│     updated_at          │
└─────────────────────────┘
           │
           │ (user_id FK)
           ↓
┌─────────────────────────┐         ┌─────────────────────────┐
│        sales            │         │      categories         │
├─────────────────────────┤         ├─────────────────────────┤
│ PK  id (INT)            │         │ PK  id (INT)            │
│ FK  user_id             │         │     name (VARCHAR)      │
│     bill_number         │         │     created_at          │
│     total_amount        │         └─────────────────────────┘
│     payment_method      │                    │
│     sale_date           │                    │ (category_id FK)
│     created_at          │                    ↓
└─────────────────────────┘         ┌─────────────────────────┐
           │                        │       products          │
           │ (sale_id FK)           ├─────────────────────────┤
           ↓                        │ PK  id (INT)            │
┌─────────────────────────┐         │     name (VARCHAR)      │
│    sales_details        │         │ FK  category_id         │
├─────────────────────────┤         │ FK  supplier_id         │
│ PK  id (INT)            │         │     price (DECIMAL)     │
│ FK  sale_id             │◄────────│     quantity (INT)      │
│ FK  product_id          │         │     reorder_level       │
│     quantity (INT)      │         │     created_at          │
│     unit_price          │         │     updated_at          │
│     subtotal            │         └─────────────────────────┘
└─────────────────────────┘                    ↑
                                               │ (supplier_id FK)
                                               │
                                    ┌─────────────────────────┐
                                    │      suppliers          │
                                    ├─────────────────────────┤
                                    │ PK  id (INT)            │
                                    │     name (VARCHAR)      │
                                    │     contact (VARCHAR)   │
                                    │     email               │
                                    │     address             │
                                    │     created_at          │
                                    └─────────────────────────┘
```

## SYSTEM WORKFLOW - BILLING PROCESS

```
START
  │
  ↓
┌─────────────────────┐
│  User Login         │
│  (Authentication)   │
└─────────────────────┘
  │
  ↓
┌─────────────────────┐
│  Select Products    │
│  (Search/Browse)    │
└─────────────────────┘
  │
  ↓
┌─────────────────────┐
│  Add to Cart        │
│  (Quantity Entry)   │
└─────────────────────┘
  │
  ↓
┌─────────────────────┐
│  Check Stock        │◄──── [Insufficient Stock] ──┐
│  Availability       │                              │
└─────────────────────┘                              │
  │                                                   │
  │ [Stock Available]                                │
  ↓                                                   │
┌─────────────────────┐                              │
│  Calculate Total    │                              │
│  (Auto Calculation) │                              │
└─────────────────────┘                              │
  │                                                   │
  ↓                                                   │
┌─────────────────────┐                              │
│  Payment Entry      │                              │
│  (Cash/Card/Online) │                              │
└─────────────────────┘                              │
  │                                                   │
  ↓                                                   │
┌─────────────────────┐                              │
│  Generate Bill      │                              │
│  (Unique Bill No.)  │                              │
└─────────────────────┘                              │
  │                                                   │
  ↓                                                   │
┌─────────────────────┐                              │
│  Update Inventory   │                              │
│  (Trigger Executed) │                              │
└─────────────────────┘                              │
  │                                                   │
  ↓                                                   │
┌─────────────────────┐                              │
│  Print/Save Bill    │                              │
└─────────────────────┘                              │
  │                                                   │
  ↓                                                   │
┌─────────────────────┐                              │
│  Low Stock Alert?   │──── [Yes] ────────────────────┘
│  (Check Threshold)  │
└─────────────────────┘
  │
  │ [No]
  ↓
END
```

## CLASS DIAGRAM - CORE MODELS

```
┌────────────────────────────────┐
│          User                  │
├────────────────────────────────┤
│ - id: int                      │
│ - username: String             │
│ - passwordHash: String         │
│ - role: UserRole               │
│ - createdAt: Timestamp         │
├────────────────────────────────┤
│ + authenticate(): boolean      │
│ + hasPermission(): boolean     │
│ + changePassword(): void       │
└────────────────────────────────┘

┌────────────────────────────────┐
│         Product                │
├────────────────────────────────┤
│ - id: int                      │
│ - name: String                 │
│ - categoryId: int              │
│ - supplierId: int              │
│ - price: BigDecimal            │
│ - quantity: int                │
│ - reorderLevel: int            │
├────────────────────────────────┤
│ + isLowStock(): boolean        │
│ + updateQuantity(): void       │
│ + calculateValue(): BigDecimal │
└────────────────────────────────┘

┌────────────────────────────────┐
│          Sale                  │
├────────────────────────────────┤
│ - id: int                      │
│ - userId: int                  │
│ - billNumber: String           │
│ - totalAmount: BigDecimal      │
│ - paymentMethod: String        │
│ - saleDate: Timestamp          │
│ - items: List<SaleItem>        │
├────────────────────────────────┤
│ + addItem(): void              │
│ + calculateTotal(): BigDecimal │
│ + generateBillNumber(): String │
└────────────────────────────────┘

┌────────────────────────────────┐
│        SaleItem                │
├────────────────────────────────┤
│ - id: int                      │
│ - saleId: int                  │
│ - productId: int               │
│ - quantity: int                │
│ - unitPrice: BigDecimal        │
│ - subtotal: BigDecimal         │
├────────────────────────────────┤
│ + calculateSubtotal(): void    │
└────────────────────────────────┘
```

## USE CASE DIAGRAM

```
                    ┌──────────────────┐
                    │   ADMIN USER     │
                    └──────────────────┘
                            │
        ┌───────────────────┼───────────────────┐
        │                   │                   │
        ↓                   ↓                   ↓
  ┌──────────┐      ┌──────────────┐    ┌──────────────┐
  │  Login   │      │Manage Products│    │Manage Users  │
  └──────────┘      └──────────────┘    └──────────────┘
        │                   │                   │
        │                   ↓                   ↓
        │           ┌──────────────┐    ┌──────────────┐
        │           │View Reports  │    │Generate Bills│
        │           └──────────────┘    └──────────────┘
        │                   │
        │                   ↓
        │           ┌──────────────┐
        │           │Export Data   │
        │           └──────────────┘
        │
        └───────────────────┐
                            │
                    ┌──────────────────┐
                    │   STAFF USER     │
                    └──────────────────┘
                            │
        ┌───────────────────┼───────────────────┐
        │                   │                   │
        ↓                   ↓                   ↓
  ┌──────────┐      ┌──────────────┐    ┌──────────────┐
  │  Login   │      │Generate Bills│    │View Products │
  └──────────┘      └──────────────┘    └──────────────┘
                            │
                            ↓
                    ┌──────────────┐
                    │Process Payment│
                    └──────────────┘
```

## SEQUENCE DIAGRAM - Sale Transaction

```
User        GUI         Service      DAO        Database
 │           │            │           │            │
 │──Select──>│            │           │            │
 │  Product  │            │           │            │
 │           │──Search───>│           │            │
 │           │  Product   │           │            │
 │           │            │──Query───>│            │
 │           │            │           │──SELECT───>│
 │           │            │           │<──Result───│
 │           │            │<──Product─│            │
 │           │<──Display──│           │            │
 │           │  Product   │           │            │
 │           │            │           │            │
 │──Add to──>│            │           │            │
 │   Cart    │            │           │            │
 │           │──Check────>│           │            │
 │           │  Stock     │           │            │
 │           │            │──Query───>│            │
 │           │            │           │──SELECT───>│
 │           │            │           │<──Stock────│
 │           │            │<──Valid───│            │
 │           │<──Added────│           │            │
 │           │            │           │            │
 │──Checkout>│            │           │            │
 │           │            │           │            │
 │           │──Create───>│           │            │
 │           │  Sale      │           │            │
 │           │            │──BEGIN────────────────>│
 │           │            │  TRANSACTION           │
 │           │            │           │            │
 │           │            │──Insert──>│            │
 │           │            │  Sale     │            │
 │           │            │           │──INSERT───>│
 │           │            │           │  sales     │
 │           │            │           │            │
 │           │            │──Insert──>│            │
 │           │            │  Items    │            │
 │           │            │           │──INSERT───>│
 │           │            │           │sales_details│
 │           │            │           │            │
 │           │            │           │──TRIGGER──>│
 │           │            │           │ (Update    │
 │           │            │           │  Stock)    │
 │           │            │           │            │
 │           │            │──COMMIT───────────────>│
 │           │            │           │            │
 │           │            │<──Success─│            │
 │           │<──Bill─────│           │            │
 │           │  Generated │           │            │
 │<──Display─│            │           │            │
 │   Bill    │            │           │            │
```

## ER DIAGRAM (Entity Relationship)

```
        ┌─────────┐
        │  USER   │
        └─────────┘
             │ 1
             │
             │ creates
             │
             │ *
        ┌─────────┐
        │  SALE   │
        └─────────┘
             │ 1
             │
             │ contains
             │
             │ *
     ┌───────────────┐
     │  SALE_DETAIL  │
     └───────────────┘
             │ *
             │
             │ references
             │
             │ 1
        ┌─────────┐         ┌──────────┐
        │ PRODUCT │─────────│ CATEGORY │
        └─────────┘ belongs  └──────────┘
             │ *      to 1
             │
             │ supplied by
             │
             │ 1
        ┌─────────┐
        │SUPPLIER │
        └─────────┘
```

