package org.example;

import lombok.extern.slf4j.Slf4j;
import org.example.data.ArcadeDBDataInserter;
import org.example.data.DataCleanupUtil;
import org.example.data.DataInserter;
import org.example.data.EdgeRelationshipBuilder;
import org.example.data.SQLDataParser;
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

import java.util.List;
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
@Slf4j
public class ArcadeDBClient {
    
    // Configuration constants
    private static final String HOST = "localhost";
    private static final int PORT = 2480;
    private static final String DATABASE = "food";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "2cb866ef";
    
    public static void main(String[] args) {
        ArcadeDBClient client = new ArcadeDBClient();
        
        // Display usage if requested or no args
        if (args.length == 0) {
            printUsage();
            return;
        }
        
        String mode = args[0].toLowerCase();
        
        switch (mode) {
            case "drop":
                // MODE 1: Drop all vertices and edges
                log.info("Starting MODE 1: DROP VERTICES AND EDGES");
                client.dropAllData();
                break;
            case "create":
                // MODE 2: Create types and insert data
                log.info("Starting MODE 2: CREATE/RECREATE TYPES AND INSERT DATA");
                client.run();
                break;
            case "clean":
                // Combined mode: drop and recreate
                log.info("Starting CLEAN AND RELOAD MODE");
                client.cleanAndReload();
                break;
            default:
                log.error("Unknown mode: {}", mode);
                printUsage();
                System.exit(1);
        }
    }
    
    private static void printUsage() {
        System.out.println("\n========== ArcadeDB HR Schema Client ==========");
        System.out.println("Usage: java -jar aracadeRemote-1.0-SNAPSHOT-all.jar <mode>\n");
        System.out.println("Modes:");
        System.out.println("  drop    - MODE 1: Drop all vertices and edges (cleanup only)");
        System.out.println("  create  - MODE 2: Create/recreate types and insert data");
        System.out.println("  clean   - Drop existing data, then create types and insert data\n");
        System.out.println("Examples:");
        System.out.println("  java -jar aracadeRemote-1.0-SNAPSHOT-all.jar drop");
        System.out.println("  java -jar aracadeRemote-1.0-SNAPSHOT-all.jar create");
        System.out.println("  java -jar aracadeRemote-1.0-SNAPSHOT-all.jar clean\n");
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
            
            // Insert data into vertices
            log.info("========== Data Insertion Starting ==========");
            SQLDataParser dataParser = new SQLDataParser();
            Map<String, List<Map<String, String>>> vertexData = dataParser.parseVertexData();
            
            DataInserter dataInserter = new ArcadeDBDataInserter(dbConnection.getDatabase());
            dataInserter.insertVertexRecords(vertexData);
            
            // Generate and insert edges based on foreign key relationships
            EdgeRelationshipBuilder edgeBuilder = new EdgeRelationshipBuilder(vertexData, foreignKeys);
            Map<String, List<Map<String, String>>> edgeData = edgeBuilder.buildEdgeRecords();
            dataInserter.insertEdgeRecords(edgeData);
            
            log.info(dataInserter.getInsertionSummary());
            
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

    public void dropAllData() {
        try {
            log.info("========== MODE 1: DROP VERTICES AND EDGES ==========");
            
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
            
            // Drop all vertices and edges
            log.info("Dropping all vertices and edges...");
            DataCleanupUtil cleanupUtil = new DataCleanupUtil(dbConnection.getDatabase());
            cleanupUtil.completeReset();
            log.info("All vertices and edges dropped successfully");
            
            log.info("========== MODE 1 Complete ==========");
            
        } catch (DatabaseNotAvailableException e) {
            log.error("FAILED: Database is not available. " +
                     "Please ensure ArcadeDB server is running on {}:{} with database '{}'", 
                     HOST, PORT, DATABASE);
            log.error("Error details: {}", e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            log.error("FAILED: Unexpected error during drop operation", e);
            System.exit(1);
        }
    }

    public void cleanAndReload() {
        try {
            log.info("========== Starting Clean and Reload Process ==========");
            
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
            
            // Clean existing data
            log.info("========== Data Cleanup Starting ==========");
            DataCleanupUtil cleanupUtil = new DataCleanupUtil(dbConnection.getDatabase());
            cleanupUtil.truncateAllData();
            log.info("All vertices and edges truncated successfully");
            
            // Now run normal initialization and data loading
            log.info("========== Data Reload Starting ==========");
            run();
            
        } catch (DatabaseNotAvailableException e) {
            log.error("FAILED: Database is not available. " +
                     "Please ensure ArcadeDB server is running on {}:{} with database '{}'", 
                     HOST, PORT, DATABASE);
            log.error("Error details: {}", e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            log.error("FAILED: Unexpected error during clean and reload", e);
            System.exit(1);
        }
    }
}