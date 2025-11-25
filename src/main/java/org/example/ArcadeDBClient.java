package org.example;

import org.example.database.DatabaseConnection;
import org.example.database.DatabaseFactory;
import org.example.exception.DatabaseNotAvailableException;
import org.example.exception.SQLFileLoadException;
import org.example.parser.HRSQLParser;
import org.example.parser.SQLParser;
import org.example.schema.ArcadeDBSchemaInitializer;
import org.example.schema.ForeignKey;
import org.example.schema.SchemaInitializer;
import org.example.schema.TableSchema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * ArcadeDB HR Schema Client
 * Main entry point for HR schema initialization
 * 
 * SOLID Principles Applied:
 * - S: Single Responsibility - only orchestrates the workflow
 * - O: Open/Closed - open for extension, closed for modification
 * - L: Liskov Substitution - uses interfaces for dependencies
 * - I: Interface Segregation - uses focused interfaces
 * - D: Dependency Inversion - depends on abstractions, not concrete classes
 */
public class ArcadeDBClient {
    
    private static final Logger log = LoggerFactory.getLogger(ArcadeDBClient.class);
    
    // Configuration constants
    private static final String HOST = "localhost";
    private static final int PORT = 2480;
    private static final String DATABASE = "food";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "2cb866ef";
    
    public static void main(String[] args) {
        ArcadeDBClient client = new ArcadeDBClient();
        client.run();
    }
    
    public void run() {
        try {
            log.info("========== HR Schema Initialization ==========");
            
            // Parse SQL file (Dependency Injection of parser)
            SQLParser sqlParser = new HRSQLParser();
            Map<String, TableSchema> tableSchemas = sqlParser.parseTableSchemas();
            Map<String, ForeignKey> foreignKeys = sqlParser.parseForeignKeys();
            
            // Initialize database connection (Factory Pattern)
            DatabaseFactory dbFactory = new DatabaseFactory(HOST, PORT, DATABASE, USERNAME, PASSWORD);
            DatabaseConnection dbConnection = dbFactory.initializeConnection();
            
            // Verify connection is established before proceeding
            if (!dbConnection.isConnected()) {
                String errorMsg = String.format(
                    "FAILED: Cannot establish connection to ArcadeDB at %s:%d with database '%s'. " +
                    "Please ensure ArcadeDB server is running and accessible.",
                    HOST, PORT, DATABASE);
                log.error(errorMsg);
                System.exit(1);
            }
            
            log.info("Database connection established successfully");
            
            // Initialize schema (Dependency Injection of initializer)
            SchemaInitializer schemaInitializer = new ArcadeDBSchemaInitializer(
                dbConnection, 
                tableSchemas, 
                foreignKeys
            );
            schemaInitializer.initializeSchema();
            
            log.info("========== Initialization Complete ==========");
            
        } catch (SQLFileLoadException e) {
            log.error("FAILED: Could not load SQL file. Please ensure HR_DUMP_SAMPLE.sql exists in resources.", e);
            System.exit(1);
        } catch (DatabaseNotAvailableException e) {
            log.error("FAILED: Database is not available. " +
                     "Please ensure ArcadeDB server is running on {}:{} with database '{}'", 
                     HOST, PORT, DATABASE);
            log.error("Error details: {}", e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            log.error("FAILED: Unexpected error during schema initialization", e);
            System.exit(1);
        }
    }
}