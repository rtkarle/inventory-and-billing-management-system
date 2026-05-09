package com.inventory.dao;

import com.inventory.model.Product;
import com.inventory.model.exceptions.InventoryException;
import java.util.List;

/**
 * Data Access Object interface for Product operations.
 */
public interface ProductDAO {
    
    /**
     * Create a new product in the database.
     * @param product Product object to create
     * @return The created product with generated ID
     * @throws InventoryException if operation fails
     */
    Product createProduct(Product product) throws InventoryException;
    
    /**
     * Get a product by ID.
     * @param id Product ID
     * @return Product object if found, null otherwise
     * @throws InventoryException if operation fails
     */
    Product getProductById(int id) throws InventoryException;
    
    /**
     * Update an existing product.
     * @param product Product object with updated information
     * @return true if update successful, false otherwise
     * @throws InventoryException if operation fails
     */
    boolean updateProduct(Product product) throws InventoryException;
    
    /**
     * Delete a product by ID.
     * @param id Product ID
     * @return true if deletion successful, false otherwise
     * @throws InventoryException if operation fails
     */
    boolean deleteProduct(int id) throws InventoryException;
    
    /**
     * Get all products.
     * @return List of all products
     * @throws InventoryException if operation fails
     */
    List<Product> getAllProducts() throws InventoryException;
    
    /**
     * Get products by category.
     * @param categoryId Category ID
     * @return List of products in the category
     * @throws InventoryException if operation fails
     */
    List<Product> getProductsByCategory(int categoryId) throws InventoryException;
    
    /**
     * Search products by name (partial match).
     * @param name Product name or part of name
     * @return List of matching products
     * @throws InventoryException if operation fails
     */
    List<Product> searchProductsByName(String name) throws InventoryException;
    
    /**
     * Get low stock products.
     * @param threshold Low stock threshold
     * @return List of products with quantity <= threshold
     * @throws InventoryException if operation fails
     */
    List<Product> getLowStockProducts(int threshold) throws InventoryException;
    
    /**
     * Update product stock quantity.
     * @param productId Product ID
     * @param quantityChange Positive for restock, negative for sale
     * @return true if update successful, false otherwise
     * @throws InventoryException if operation fails
     */
    boolean updateStock(int productId, int quantityChange) throws InventoryException;
    
    /**
     * Get current stock quantity for a product.
     * @param productId Product ID
     * @return Current stock quantity
     * @throws InventoryException if operation fails
     */
    int getCurrentStock(int productId) throws InventoryException;
    
    /**
     * Get total inventory value.
     * @return Total value of all products (price * quantity)
     * @throws InventoryException if operation fails
     */
    double getTotalInventoryValue() throws InventoryException;
}