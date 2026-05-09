package com.inventory.db;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DBConnectionTest {
    
    @Test
    void testSingletonInstance() {
        DBConnection instance1 = DBConnection.getInstance();
        DBConnection instance2 = DBConnection.getInstance();
        
        assertNotNull(instance1);
        assertNotNull(instance2);
        assertSame(instance1, instance2);
    }
    
    @Test
    void testGetInstanceNotNull() {
        DBConnection instance = DBConnection.getInstance();
        assertNotNull(instance);
    }
    
    @Test
    void testConnectionPoolInitialization() {
        // This test verifies that the connection pool can be initialized
        // without throwing exceptions
        DBConnection instance = DBConnection.getInstance();
        assertNotNull(instance);
        
        // Note: We can't actually test connection without a real database,
        // but we can verify the instance is created successfully
    }
}