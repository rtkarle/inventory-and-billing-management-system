package com.inventory.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.Date;

class ProductTest {
    
    @Test
    void testProductCreation() {
        Product product = new Product("Laptop", 1, new BigDecimal("999.99"), 10, 5);
        assertNotNull(product);
        assertEquals("Laptop", product.getName());
        assertEquals(1, product.getCategoryId());
        assertEquals(new BigDecimal("999.99"), product.getPrice());
        assertEquals(10, product.getQuantity());
        assertEquals(5, product.getSupplierId());
        assertNotNull(product.getCreatedAt());
        assertNotNull(product.getUpdatedAt());
    }
    
    @Test
    void testValidation() {
        Product product = new Product();
        
        // Test invalid product
        assertFalse(product.isValid());
        
        // Set valid data
        product.setName("Valid Product");
        product.setCategoryId(1);
        product.setPrice(new BigDecimal("100.00"));
        product.setQuantity(10);
        product.setSupplierId(1);
        
        assertTrue(product.isValid());
    }
    
    @Test
    void testNameValidation() {
        Product product = new Product();
        
        // Test null name
        assertFalse(product.validateName());
        
        // Test empty name
        product.setName("");
        assertFalse(product.validateName());
        
        // Test whitespace name
        product.setName("   ");
        assertFalse(product.validateName());
        
        // Test too long name
        product.setName("a".repeat(101));
        assertFalse(product.validateName());
        
        // Test valid name
        product.setName("Valid Product Name");
        assertTrue(product.validateName());
    }
    
    @Test
    void testPriceValidation() {
        Product product = new Product();
        
        // Test null price
        assertFalse(product.validatePrice());
        
        // Test negative price
        product.setPrice(new BigDecimal("-10.00"));
        assertFalse(product.validatePrice());
        
        // Test zero price (valid for free items)
        product.setPrice(BigDecimal.ZERO);
        assertTrue(product.validatePrice());
        
        // Test positive price
        product.setPrice(new BigDecimal("99.99"));
        assertTrue(product.validatePrice());
    }
    
    @Test
    void testQuantityValidation() {
        Product product = new Product();
        
        // Test negative quantity
        product.setQuantity(-1);
        assertFalse(product.validateQuantity());
        
        // Test zero quantity
        product.setQuantity(0);
        assertTrue(product.validateQuantity());
        
        // Test positive quantity
        product.setQuantity(10);
        assertTrue(product.validateQuantity());
    }
    
    @Test
    void testCategoryIdValidation() {
        Product product = new Product();
        
        // Test zero category ID
        product.setCategoryId(0);
        assertFalse(product.validateCategoryId());
        
        // Test negative category ID
        product.setCategoryId(-1);
        assertFalse(product.validateCategoryId());
        
        // Test positive category ID
        product.setCategoryId(1);
        assertTrue(product.validateCategoryId());
    }
    
    @Test
    void testSupplierIdValidation() {
        Product product = new Product();
        
        // Test zero supplier ID
        product.setSupplierId(0);
        assertFalse(product.validateSupplierId());
        
        // Test negative supplier ID
        product.setSupplierId(-1);
        assertFalse(product.validateSupplierId());
        
        // Test positive supplier ID
        product.setSupplierId(1);
        assertTrue(product.validateSupplierId());
    }
    
    @Test
    void testStockMethods() {
        Product product = new Product("Test", 1, new BigDecimal("10.00"), 5, 1);
        
        // Test low stock
        assertTrue(product.isLowStock(5)); // quantity <= threshold
        assertFalse(product.isLowStock(4)); // quantity > threshold
        
        // Test out of stock
        assertFalse(product.isOutOfStock());
        product.setQuantity(0);
        assertTrue(product.isOutOfStock());
        
        // Test sufficient stock
        product.setQuantity(10);
        assertTrue(product.hasSufficientStock(5));
        assertFalse(product.hasSufficientStock(15));
    }
    
    @Test
    void testStockUpdates() {
        Product product = new Product("Test", 1, new BigDecimal("10.00"), 10, 1);
        Date originalUpdatedAt = product.getUpdatedAt();
        
        // Test increase stock
        product.increaseStock(5);
        assertEquals(15, product.getQuantity());
        assertNotEquals(originalUpdatedAt, product.getUpdatedAt());
        
        // Test decrease stock
        originalUpdatedAt = product.getUpdatedAt();
        product.decreaseStock(3);
        assertEquals(12, product.getQuantity());
        assertNotEquals(originalUpdatedAt, product.getUpdatedAt());
        
        // Test invalid decrease (more than available)
        product.decreaseStock(20);
        assertEquals(12, product.getQuantity()); // Should not change
        
        // Test invalid decrease (negative amount)
        product.decreaseStock(-5);
        assertEquals(12, product.getQuantity()); // Should not change
    }
    
    @Test
    void testTotalValue() {
        Product product = new Product("Test", 1, new BigDecimal("25.50"), 4, 1);
        BigDecimal expected = new BigDecimal("102.00"); // 25.50 * 4
        assertEquals(expected, product.getTotalValue());
    }
    
    @Test
    void testEqualsAndHashCode() {
        Product product1 = new Product(1, "Product A", 1, new BigDecimal("10.00"), 5, 1);
        Product product2 = new Product(1, "Product A", 1, new BigDecimal("10.00"), 5, 1);
        Product product3 = new Product(2, "Product B", 2, new BigDecimal("20.00"), 10, 2);
        
        // Test equals
        assertEquals(product1, product2);
        assertNotEquals(product1, product3);
        
        // Test hashCode consistency
        assertEquals(product1.hashCode(), product2.hashCode());
        assertNotEquals(product1.hashCode(), product3.hashCode());
    }
    
    @Test
    void testToString() {
        Product product = new Product(1, "Test Product", 1, new BigDecimal("99.99"), 10, 1);
        String str = product.toString();
        
        assertTrue(str.contains("id=1"));
        assertTrue(str.contains("name='Test Product'"));
        assertTrue(str.contains("price=99.99"));
        assertTrue(str.contains("quantity=10"));
    }
    
    // Helper method for creating test product with ID
    private Product new Product(int id, String name, int categoryId, BigDecimal price, int quantity, int supplierId) {
        Product product = new Product(name, categoryId, price, quantity, supplierId);
        product.setId(id);
        return product;
    }
}