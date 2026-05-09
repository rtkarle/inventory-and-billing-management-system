package com.inventory.service;

import com.inventory.dao.ProductDAO;
import com.inventory.model.Product;
import com.inventory.model.exceptions.InsufficientStockException;
import com.inventory.model.exceptions.InventoryException;
import com.inventory.model.exceptions.ProductNotFoundException;
import com.inventory.model.exceptions.ValidationException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of Product Management Service with business logic validation,
 * stock management, and search functionality.
 */
public class ProductServiceImpl implements ProductService {
    
    private final ProductDAO productDAO;
    
    /**
     * Constructor with dependency injection.
     * 
     * @param productDAO ProductDAO implementation
     */
    public ProductServiceImpl(ProductDAO productDAO) {
        this.productDAO = productDAO;
    }
    
    @Override
    public Product addProduct(Product product) throws ValidationException {
        // Validate product
        if (product == null) {
            throw new ValidationException("Product cannot be null");
        }
        
        if (!product.isValid()) {
            throw new ValidationException("Invalid product data");
        }
        
        // Set timestamps
        product.setCreatedAt(new Date());
        product.setUpdatedAt(new Date());
        
        try {
            // Create product in database
            return productDAO.createProduct(product);
        } catch (InventoryException e) {
            throw new ValidationException("Failed to add product: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean updateProduct(Product product) throws ValidationException, ProductNotFoundException {
        // Validate product
        if (product == null) {
            throw new ValidationException("Product cannot be null");
        }
        
        if (!product.isValid()) {
            throw new ValidationException("Invalid product data");
        }
        
        // Check if product exists
        Product existingProduct;
        try {
            existingProduct = productDAO.getProductById(product.getId());
            if (existingProduct == null) {
                throw new ProductNotFoundException("Product with ID " + product.getId() + " not found");
            }
        } catch (InventoryException e) {
            throw new ProductNotFoundException("Failed to check product existence: " + e.getMessage(), e);
        }
        
        // Update timestamp
        product.setUpdatedAt(new Date());
        
        try {
            // Update product in database
            return productDAO.updateProduct(product);
        } catch (InventoryException e) {
            throw new ValidationException("Failed to update product: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean deleteProduct(int productId) throws ProductNotFoundException, ValidationException {
        // Validate product ID
        if (productId <= 0) {
            throw new ValidationException("Invalid product ID");
        }
        
        // Check if product exists
        try {
            Product product = productDAO.getProductById(productId);
            if (product == null) {
                throw new ProductNotFoundException("Product with ID " + productId + " not found");
            }
            
            // Check if product has any sales (in a real system, we would check sales_details table)
            // For now, we'll allow deletion but in production we should check references
            
            // Delete product
            return productDAO.deleteProduct(productId);
            
        } catch (InventoryException e) {
            throw new ProductNotFoundException("Failed to delete product: " + e.getMessage(), e);
        }
    }
    
    @Override
    public Product getProductById(int productId) throws ProductNotFoundException {
        // Validate product ID
        if (productId <= 0) {
            throw new ProductNotFoundException("Invalid product ID");
        }
        
        try {
            Product product = productDAO.getProductById(productId);
            if (product == null) {
                throw new ProductNotFoundException("Product with ID " + productId + " not found");
            }
            return product;
        } catch (InventoryException e) {
            throw new ProductNotFoundException("Failed to get product: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Product> getAllProducts() {
        try {
            return productDAO.getAllProducts();
        } catch (InventoryException e) {
            // Log error and return empty list
            System.err.println("Failed to get all products: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    public List<Product> searchProductsByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return getAllProducts();
        }
        
        try {
            return productDAO.searchProductsByName(name.trim());
        } catch (InventoryException e) {
            // Log error and return empty list
            System.err.println("Failed to search products by name: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    public List<Product> getProductsByCategory(int categoryId) {
        if (categoryId <= 0) {
            return new ArrayList<>();
        }
        
        try {
            return productDAO.getProductsByCategory(categoryId);
        } catch (InventoryException e) {
            // Log error and return empty list
            System.err.println("Failed to get products by category: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    public List<Product> getLowStockProducts(int threshold) {
        if (threshold < 0) {
            return new ArrayList<>();
        }
        
        try {
            return productDAO.getLowStockProducts(threshold);
        } catch (InventoryException e) {
            // Log error and return empty list
            System.err.println("Failed to get low stock products: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    public boolean updateStock(int productId, int quantityChange) 
            throws ProductNotFoundException, InsufficientStockException {
        
        // Validate inputs
        if (productId <= 0) {
            throw new ProductNotFoundException("Invalid product ID");
        }
        
        if (quantityChange == 0) {
            return true; // No change needed
        }
        
        try {
            // Get current product
            Product product = productDAO.getProductById(productId);
            if (product == null) {
                throw new ProductNotFoundException("Product with ID " + productId + " not found");
            }
            
            // Check if resulting quantity would be negative
            int newQuantity = product.getQuantity() + quantityChange;
            if (newQuantity < 0) {
                throw new InsufficientStockException(
                    "Insufficient stock for product '" + product.getName() + 
                    "'. Available: " + product.getQuantity() + 
                    ", Requested reduction: " + (-quantityChange)
                );
            }
            
            // Update stock
            return productDAO.updateStock(productId, quantityChange);
            
        } catch (InventoryException e) {
            throw new ProductNotFoundException("Failed to update stock: " + e.getMessage(), e);
        }
    }
    
    @Override
    public int getCurrentStock(int productId) throws ProductNotFoundException {
        // Validate product ID
        if (productId <= 0) {
            throw new ProductNotFoundException("Invalid product ID");
        }
        
        try {
            Product product = productDAO.getProductById(productId);
            if (product == null) {
                throw new ProductNotFoundException("Product with ID " + productId + " not found");
            }
            return product.getQuantity();
        } catch (InventoryException e) {
            throw new ProductNotFoundException("Failed to get current stock: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean hasSufficientStock(int productId, int requestedQuantity) throws ProductNotFoundException {
        // Validate inputs
        if (productId <= 0) {
            throw new ProductNotFoundException("Invalid product ID");
        }
        
        if (requestedQuantity <= 0) {
            throw new ValidationException("Requested quantity must be positive");
        }
        
        try {
            int currentStock = getCurrentStock(productId);
            return currentStock >= requestedQuantity;
        } catch (ValidationException e) {
            throw new ProductNotFoundException(e.getMessage(), e);
        }
    }
    
    @Override
    public BigDecimal getTotalInventoryValue() {
        try {
            double totalValue = productDAO.getTotalInventoryValue();
            return BigDecimal.valueOf(totalValue);
        } catch (InventoryException e) {
            // Log error and return zero
            System.err.println("Failed to get total inventory value: " + e.getMessage());
            return BigDecimal.ZERO;
        }
    }
    
    @Override
    public int getProductCount() {
        try {
            List<Product> products = productDAO.getAllProducts();
            return products.size();
        } catch (InventoryException e) {
            // Log error and return zero
            System.err.println("Failed to get product count: " + e.getMessage());
            return 0;
        }
    }
    
    @Override
    public List<Product> getOutOfStockProducts() {
        return getLowStockProducts(0);
    }
    
    @Override
    public boolean restockProduct(int productId, int quantity) 
            throws ProductNotFoundException, ValidationException {
        
        // Validate quantity
        if (quantity <= 0) {
            throw new ValidationException("Restock quantity must be positive");
        }
        
        return updateStock(productId, quantity);
    }
    
    @Override
    public boolean changePrice(int productId, BigDecimal newPrice) 
            throws ProductNotFoundException, ValidationException {
        
        // Validate inputs
        if (productId <= 0) {
            throw new ProductNotFoundException("Invalid product ID");
        }
        
        if (newPrice == null || newPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("Invalid price");
        }
        
        try {
            // Get product
            Product product = productDAO.getProductById(productId);
            if (product == null) {
                throw new ProductNotFoundException("Product with ID " + productId + " not found");
            }
            
            // Update price
            product.setPrice(newPrice);
            product.setUpdatedAt(new Date());
            
            return productDAO.updateProduct(product);
            
        } catch (InventoryException e) {
            throw new ProductNotFoundException("Failed to change price: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Product> searchProducts(String name, int categoryId, BigDecimal minPrice, 
                                       BigDecimal maxPrice, boolean inStockOnly) {
        
        List<Product> results = new ArrayList<>();
        
        try {
            // Start with all products or filtered by category
            if (categoryId > 0) {
                results = productDAO.getProductsByCategory(categoryId);
            } else {
                results = productDAO.getAllProducts();
            }
            
            // Apply filters
            results = results.stream()
                .filter(product -> name == null || name.trim().isEmpty() || 
                        product.getName().toLowerCase().contains(name.toLowerCase().trim()))
                .filter(product -> minPrice == null || product.getPrice().compareTo(minPrice) >= 0)
                .filter(product -> maxPrice == null || product.getPrice().compareTo(maxPrice) <= 0)
                .filter(product -> !inStockOnly || product.getQuantity() > 0)
                .collect(Collectors.toList());
                
        } catch (InventoryException e) {
            // Log error and return empty list
            System.err.println("Failed to search products: " + e.getMessage());
        }
        
        return results;
    }
    
    @Override
    public List<Product> getProductsSorted(String sortBy, boolean ascending) {
        List<Product> products = getAllProducts();
        
        Comparator<Product> comparator;
        switch (sortBy.toLowerCase()) {
            case "price":
                comparator = Comparator.comparing(Product::getPrice);
                break;
            case "quantity":
                comparator = Comparator.comparing(Product::getQuantity);
                break;
            case "createdat":
                comparator = Comparator.comparing(Product::getCreatedAt);
                break;
            case "name":
            default:
                comparator = Comparator.comparing(Product::getName);
                break;
        }
        
        if (!ascending) {
            comparator = comparator.reversed();
        }
        
        return products.stream()
                .sorted(comparator)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Product> getProductsPaginated(int page, int pageSize) {
        if (page <= 0 || pageSize <= 0) {
            return new ArrayList<>();
        }
        
        List<Product> allProducts = getAllProducts();
        int startIndex = (page - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, allProducts.size());
        
        if (startIndex >= allProducts.size()) {
            return new ArrayList<>();
        }
        
        return allProducts.subList(startIndex, endIndex);
    }
    
    /**
     * Get products that need reordering (below reorder point).
     * 
     * @param reorderPoint Reorder point threshold
     * @return List of products needing reorder
     */
    public List<Product> getProductsNeedingReorder(int reorderPoint) {
        return getLowStockProducts(reorderPoint);
    }
    
    /**
     * Get product value (price * quantity) for a specific product.
     * 
     * @param productId Product ID
     * @return Product value
     * @throws ProductNotFoundException if product not found
     */
    public BigDecimal getProductValue(int productId) throws ProductNotFoundException {
        Product product = getProductById(productId);
        return product.getTotalValue();
    }
}