package org.example.database;

import com.arcadedb.remote.RemoteDatabase;

/**
 * Interface for database connection management
 * Follows Dependency Inversion Principle
 */
public interface DatabaseConnection {
    /**
     * Connect to the database
     */
    void connect() throws Exception;
    
    /**
     * Get the database instance
     */
    RemoteDatabase getDatabase();
    
    /**
     * Close the connection
     */
    void close();
    
    /**
     * Check if connected
     */
    boolean isConnected();
}
