package com.inventory.dao;

import com.inventory.model.Supplier;
import com.inventory.model.exceptions.InventoryException;
import java.util.List;

/**
 * Data Access Object interface for Supplier operations.
 */
public interface SupplierDAO {
    
    /**
     * Create a new supplier in the database.
     * @param supplier Supplier object to create
     * @return The created supplier with generated ID
     * @throws InventoryException if operation fails
     */
    Supplier createSupplier(Supplier supplier) throws InventoryException;
    
    /**
     * Get a supplier by ID.
     * @param id Supplier ID
     * @return Supplier object if found, null otherwise
     * @throws InventoryException if operation fails
     */
    Supplier getSupplierById(int id) throws InventoryException;
    
    /**
     * Get a supplier by name.
     * @param name Supplier name
     * @return Supplier object if found, null otherwise
     * @throws InventoryException if operation fails
     */
    Supplier getSupplierByName(String name) throws InventoryException;
    
    /**
     * Update an existing supplier.
     * @param supplier Supplier object with updated information
     * @return true if update successful, false otherwise
     * @throws InventoryException if operation fails
     */
    boolean updateSupplier(Supplier supplier) throws InventoryException;
    
    /**
     * Delete a supplier by ID.
     * @param id Supplier ID
     * @return true if deletion successful, false otherwise
     * @throws InventoryException if operation fails
     */
    boolean deleteSupplier(int id) throws InventoryException;
    
    /**
     * Get all suppliers.
     * @return List of all suppliers
     * @throws InventoryException if operation fails
     */
    List<Supplier> getAllSuppliers() throws InventoryException;
    
    /**
     * Search suppliers by name (partial match).
     * @param name Supplier name or part of name
     * @return List of matching suppliers
     * @throws InventoryException if operation fails
     */
    List<Supplier> searchSuppliersByName(String name) throws InventoryException;
    
    /**
     * Get suppliers with products in low stock.
     * @param threshold Low stock threshold
     * @return List of suppliers with low stock products
     * @throws InventoryException if operation fails
     */
    List<Supplier> getSuppliersWithLowStockProducts(int threshold) throws InventoryException;
    
    /**
     * Get supplier product count.
     * @param supplierId Supplier ID
     * @return Number of products supplied by this supplier
     * @throws InventoryException if operation fails
     */
    int getProductCountBySupplier(int supplierId) throws InventoryException;
}