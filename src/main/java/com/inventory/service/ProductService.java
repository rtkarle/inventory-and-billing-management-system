package com.inventory.service;

import com.inventory.model.Product;
import com.inventory.model.exceptions.InsufficientStockException;
import com.inventory.model.exceptions.ProductNotFoundException;
import com.inventory.model.exceptions.ValidationException;
import java.math.BigDecimal;
import java.util.List;

/**
 * Product Management Service interface for product CRUD operations,
 * stock management, search functionality, and low stock alerts.
 */
public interface ProductService {
    
    /**
     * Add a new product to inventory.
     * 
     * @param product Product to add
     * @return Created product with generated ID
     * @throws ValidationException if product validation fails
     */
    Product addProduct(Product product) throws ValidationException;
    
    /**
     * Update an existing product.
     * 
     * @param product Product with updated information
     * @return true if update successful
     * @throws ValidationException if product validation fails
     * @throws ProductNotFoundException if product not found
     */
    boolean updateProduct(Product product) throws ValidationException, ProductNotFoundException;
    
    /**
     * Delete a product by ID.
     * 
     * @param productId Product ID to delete
     * @return true if deletion successful
     * @throws ProductNotFoundException if product not found
     * @throws ValidationException if product is referenced in sales
     */
    boolean deleteProduct(int productId) throws ProductNotFoundException, ValidationException;
    
    /**
     * Get product by ID.
     * 
     * @param productId Product ID
     * @return Product object
     * @throws ProductNotFoundException if product not found
     */
    Product getProductById(int productId) throws ProductNotFoundException;
    
    /**
     * Get all products.
     * 
     * @return List of all products
     */
    List<Product> getAllProducts();
    
    /**
     * Search products by name with partial matching.
     * 
     * @param name Product name or part of name
     * @return List of matching products
     */
    List<Product> searchProductsByName(String name);
    
    /**
     * Get products by category.
     * 
     * @param categoryId Category ID
     * @return List of products in the category
     */
    List<Product> getProductsByCategory(int categoryId);
    
    /**
     * Get low stock products below threshold.
     * 
     * @param threshold Low stock threshold
     * @return List of low stock products
     */
    List<Product> getLowStockProducts(int threshold);
    
    /**
     * Update product stock quantity.
     * 
     * @param productId Product ID
     * @param quantityChange Positive for restock, negative for sale
     * @return true if update successful
     * @throws ProductNotFoundException if product not found
     * @throws InsufficientStockException if resulting quantity would be negative
     */
    boolean updateStock(int productId, int quantityChange) 
            throws ProductNotFoundException, InsufficientStockException;
    
    /**
     * Get current stock quantity for a product.
     * 
     * @param productId Product ID
     * @return Current stock quantity
     * @throws ProductNotFoundException if product not found
     */
    int getCurrentStock(int productId) throws ProductNotFoundException;
    
    /**
     * Check if product has sufficient stock.
     * 
     * @param productId Product ID
     * @param requestedQuantity Quantity requested
     * @return true if sufficient stock available
     * @throws ProductNotFoundException if product not found
     */
    boolean hasSufficientStock(int productId, int requestedQuantity) throws ProductNotFoundException;
    
    /**
     * Get total inventory value (sum of price * quantity for all products).
     * 
     * @return Total inventory value
     */
    BigDecimal getTotalInventoryValue();
    
    /**
     * Get product count.
     * 
     * @return Total number of products
     */
    int getProductCount();
    
    /**
     * Get out of stock products.
     * 
     * @return List of products with zero quantity
     */
    List<Product> getOutOfStockProducts();
    
    /**
     * Restock product with specified quantity.
     * 
     * @param productId Product ID
     * @param quantity Quantity to add
     * @return true if restock successful
     * @throws ProductNotFoundException if product not found
     * @throws ValidationException if quantity is not positive
     */
    boolean restockProduct(int productId, int quantity) 
            throws ProductNotFoundException, ValidationException;
    
    /**
     * Apply price change to product.
     * 
     * @param productId Product ID
     * @param newPrice New price
     * @return true if price change successful
     * @throws ProductNotFoundException if product not found
     * @throws ValidationException if new price is invalid
     */
    boolean changePrice(int productId, BigDecimal newPrice) 
            throws ProductNotFoundException, ValidationException;
    
    /**
     * Search products with multiple criteria.
     * 
     * @param name Product name (optional, partial match)
     * @param categoryId Category ID (optional, 0 for all categories)
     * @param minPrice Minimum price (optional)
     * @param maxPrice Maximum price (optional)
     * @param inStockOnly Only include products in stock
     * @return List of matching products
     */
    List<Product> searchProducts(String name, int categoryId, BigDecimal minPrice, 
                                BigDecimal maxPrice, boolean inStockOnly);
    
    /**
     * Get products sorted by various criteria.
     * 
     * @param sortBy Field to sort by ("name", "price", "quantity", "createdAt")
     * @param ascending true for ascending order, false for descending
     * @return Sorted list of products
     */
    List<Product> getProductsSorted(String sortBy, boolean ascending);
    
    /**
     * Get paginated products.
     * 
     * @param page Page number (starting from 1)
     * @param pageSize Number of products per page
     * @return List of products for the page
     */
    List<Product> getProductsPaginated(int page, int pageSize);
}