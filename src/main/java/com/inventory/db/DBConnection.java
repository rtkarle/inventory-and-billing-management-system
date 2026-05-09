package com.inventory.db;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;
import java.io.InputStream;
import java.io.IOException;

/**
 * Database connection manager using HikariCP connection pooling.
 * Manages database connections, provides connection testing,
 * and handles connection lifecycle.
 */
public class DBConnection {
    
    private static DBConnection instance;
    private HikariDataSource dataSource;
    
    private DBConnection() {
        initializeDataSource();
    }
    
    /**
     * Get singleton instance of DBConnection
     * @return DBConnection instance
     */
    public static synchronized DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }
    
    /**
     * Initialize HikariCP data source from application.properties
     */
    private void initializeDataSource() {
        try {
            Properties props = loadProperties();
            HikariConfig config = new HikariConfig();
            
            // Required configuration
            config.setJdbcUrl(props.getProperty("db.url", "jdbc:mysql://localhost:3306/inventory_db"));
            config.setUsername(props.getProperty("db.username", "root"));
            config.setPassword(props.getProperty("db.password", ""));
            
            // Connection pool configuration
            config.setMaximumPoolSize(Integer.parseInt(props.getProperty("db.pool.maxSize", "10")));
            config.setMinimumIdle(Integer.parseInt(props.getProperty("db.pool.minIdle", "5")));
            config.setConnectionTimeout(Long.parseLong(props.getProperty("db.pool.connectionTimeout", "30000")));
            config.setIdleTimeout(Long.parseLong(props.getProperty("db.pool.idleTimeout", "600000")));
            config.setMaxLifetime(Long.parseLong(props.getProperty("db.pool.maxLifetime", "1800000")));
            
            // MySQL specific configuration
            config.addDataSourceProperty("cachePrepStmts", props.getProperty("db.mysql.cachePrepStmts", "true"));
            config.addDataSourceProperty("prepStmtCacheSize", props.getProperty("db.mysql.prepStmtCacheSize", "250"));
            config.addDataSourceProperty("prepStmtCacheSqlLimit", props.getProperty("db.mysql.prepStmtCacheSqlLimit", "2048"));
            config.addDataSourceProperty("useServerPrepStmts", props.getProperty("db.mysql.useServerPrepStmts", "true"));
            config.addDataSourceProperty("useLocalSessionState", props.getProperty("db.mysql.useLocalSessionState", "true"));
            config.addDataSourceProperty("rewriteBatchedStatements", props.getProperty("db.mysql.rewriteBatchedStatements", "true"));
            config.addDataSourceProperty("cacheResultSetMetadata", props.getProperty("db.mysql.cacheResultSetMetadata", "true"));
            config.addDataSourceProperty("cacheServerConfiguration", props.getProperty("db.mysql.cacheServerConfiguration", "true"));
            config.addDataSourceProperty("elideSetAutoCommits", props.getProperty("db.mysql.elideSetAutoCommits", "true"));
            config.addDataSourceProperty("maintainTimeStats", props.getProperty("db.mysql.maintainTimeStats", "false"));
            
            // Connection test configuration
            config.setConnectionTestQuery("SELECT 1");
            config.setConnectionInitSql("SET time_zone = '+00:00'");
            
            dataSource = new HikariDataSource(config);
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize database connection pool", e);
        }
    }
    
    /**
     * Load properties from application.properties file
     * @return Properties object
     * @throws IOException if properties file cannot be loaded
     */
    private Properties loadProperties() throws IOException {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            if (input != null) {
                props.load(input);
            } else {
                // Use default properties if file not found
                setDefaultProperties(props);
            }
        }
        return props;
    }
    
    /**
     * Set default properties for development
     * @param props Properties object to populate
     */
    private void setDefaultProperties(Properties props) {
        props.setProperty("db.url", "jdbc:mysql://localhost:3306/inventory_db");
        props.setProperty("db.username", "root");
        props.setProperty("db.password", "");
        props.setProperty("db.pool.maxSize", "10");
        props.setProperty("db.pool.minIdle", "5");
        props.setProperty("db.pool.connectionTimeout", "30000");
        props.setProperty("db.pool.idleTimeout", "600000");
        props.setProperty("db.pool.maxLifetime", "1800000");
        props.setProperty("db.mysql.cachePrepStmts", "true");
        props.setProperty("db.mysql.prepStmtCacheSize", "250");
        props.setProperty("db.mysql.prepStmtCacheSqlLimit", "2048");
        props.setProperty("db.mysql.useServerPrepStmts", "true");
        props.setProperty("db.mysql.useLocalSessionState", "true");
        props.setProperty("db.mysql.rewriteBatchedStatements", "true");
        props.setProperty("db.mysql.cacheResultSetMetadata", "true");
        props.setProperty("db.mysql.cacheServerConfiguration", "true");
        props.setProperty("db.mysql.elideSetAutoCommits", "true");
        props.setProperty("db.mysql.maintainTimeStats", "false");
    }
    
    /**
     * Get a database connection from the pool
     * @return Connection object
     * @throws SQLException if connection cannot be obtained
     */
    public Connection getConnection() throws SQLException {
        if (dataSource == null) {
            throw new SQLException("DataSource is not initialized");
        }
        return dataSource.getConnection();
    }
    
    /**
     * Close a connection (returns it to the pool)
     * @param conn Connection to close
     */
    public void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                // Log warning but don't throw - connection pool will handle
                System.err.println("Warning: Failed to close connection: " + e.getMessage());
            }
        }
    }
    
    /**
     * Close all connections and shutdown the connection pool
     */
    public void closeAllConnections() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }
    
    /**
     * Test database connection
     * @return true if connection test succeeds, false otherwise
     */
    public boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
    
    /**
     * Get connection pool statistics
     * @return String containing pool statistics
     */
    public String getPoolStats() {
        if (dataSource == null) {
            return "DataSource not initialized";
        }
        
        return String.format(
            "Pool Stats: Active=%d, Idle=%d, Total=%d, Waiting=%d",
            dataSource.getHikariPoolMXBean().getActiveConnections(),
            dataSource.getHikariPoolMXBean().getIdleConnections(),
            dataSource.getHikariPoolMXBean().getTotalConnections(),
            dataSource.getHikariPoolMXBean().getThreadsAwaitingConnection()
        );
    }
    
    /**
     * Reset the connection pool (for testing/recovery)
     */
    public synchronized void reset() {
        closeAllConnections();
        initializeDataSource();
    }
}