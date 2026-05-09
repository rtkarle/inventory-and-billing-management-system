package com.inventory.dao;

import com.inventory.model.Category;
import com.inventory.model.exceptions.InventoryException;
import java.util.List;

/**
 * Data Access Object interface for Category operations.
 */
public interface CategoryDAO {
    
    /**
     * Create a new category in the database.
     * @param category Category object to create
     * @return The created category with generated ID
     * @throws InventoryException if operation fails
     */
    Category createCategory(Category category) throws InventoryException;
    
    /**
     * Get a category by ID.
     * @param id Category ID
     * @return Category object if found, null otherwise
     * @throws InventoryException if operation fails
     */
    Category getCategoryById(int id) throws InventoryException;
    
    /**
     * Get a category by name.
     * @param name Category name
     * @return Category object if found, null otherwise
     * @throws InventoryException if operation fails
     */
    Category getCategoryByName(String name) throws InventoryException;
    
    /**
     * Update an existing category.
     * @param category Category object with updated information
     * @return true if update successful, false otherwise
     * @throws InventoryException if operation fails
     */
    boolean updateCategory(Category category) throws InventoryException;
    
    /**
     * Delete a category by ID.
     * @param id Category ID
     * @return true if deletion successful, false otherwise
     * @throws InventoryException if operation fails
     */
    boolean deleteCategory(int id) throws InventoryException;
    
    /**
     * Get all categories.
     * @return List of all categories
     * @throws InventoryException if operation fails
     */
    List<Category> getAllCategories() throws InventoryException;
    
    /**
     * Check if category has any products.
     * @param categoryId Category ID
     * @return true if category has products, false otherwise
     * @throws InventoryException if operation fails
     */
    boolean hasProducts(int categoryId) throws InventoryException;
    
    /**
     * Get category count.
     * @return Total number of categories
     * @throws InventoryException if operation fails
     */
    int getCategoryCount() throws InventoryException;
}