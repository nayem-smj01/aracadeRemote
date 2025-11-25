package org.example.schema;

import org.example.database.DatabaseConnection;

/**
 * Interface for schema initialization
 * Follows Interface Segregation Principle
 */
public interface SchemaInitializer {
    /**
     * Initialize the database schema with vertex and edge types
     */
    void initializeSchema();
    
    /**
     * Create vertex types for tables
     */
    void createVertexTypes();
    
    /**
     * Create edge types for foreign keys
     */
    void createEdgeTypes();
    
    /**
     * Display the created schema
     */
    void displaySchema();
}
