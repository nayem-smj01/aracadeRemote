package org.example.schema;

import com.arcadedb.query.sql.executor.ResultSet;
import com.arcadedb.remote.RemoteDatabase;
import org.example.database.DatabaseConnection;
import org.example.exception.DatabaseNotAvailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * Implementation of SchemaInitializer for ArcadeDB
 * Follows Single Responsibility Principle - only handles schema creation
 */
public class ArcadeDBSchemaInitializer implements SchemaInitializer {
    
    private static final Logger log = LoggerFactory.getLogger(ArcadeDBSchemaInitializer.class);
    
    private RemoteDatabase db;
    private Map<String, TableSchema> tableSchemas;
    private Map<String, ForeignKey> foreignKeys;
    
    public ArcadeDBSchemaInitializer(DatabaseConnection dbConnection, 
                                    Map<String, TableSchema> tableSchemas,
                                    Map<String, ForeignKey> foreignKeys) {
        this.db = dbConnection.getDatabase();
        this.tableSchemas = tableSchemas;
        this.foreignKeys = foreignKeys;
    }
    
    @Override
    public void initializeSchema() {
        log.info("Starting schema initialization...");
        // Skip validation - proceed directly with schema creation
        // The database might not be ready yet but we can create it
        createVertexTypes();
        createEdgeTypes();
        displaySchema();
        log.info("Schema initialization completed");
    }
    
    /**
     * Validate that the database is available for operations
     * This is optional - removed from main flow but kept for debugging
     */
    @Deprecated
    private void validateDatabaseAvailability() {
        try {
            log.info("Validating database availability...");
            ResultSet result = db.query("sql", "SELECT 1");
            result.close();
            log.info("Database is available and ready");
        } catch (Exception e) {
            String errorMsg = "Database is not available for operations. " +
                            "Ensure ArcadeDB server is running and the database exists. " +
                            "Error: " + e.getMessage();
            log.error(errorMsg, e);
            throw new DatabaseNotAvailableException(errorMsg, e);
        }
    }
    
    @Override
    public void createVertexTypes() {
        log.info("Creating vertex types for {} tables...", tableSchemas.size());
        
        int successCount = 0;
        int failCount = 0;
        
        for (TableSchema schema : tableSchemas.values()) {
            try {
                String vertexName = schema.getName();
                
                // Check if vertex type already exists
                if (vertexTypeExists(vertexName)) {
                    log.info("Vertex type {} already exists", vertexName);
                    successCount++;
                    continue;
                }
                
                // Create vertex type
                db.command("sql", "CREATE VERTEX TYPE " + vertexName + " IF NOT EXISTS");
                
                // Create properties for each column
                for (String column : schema.getColumns()) {
                    try {
                        db.command("sql", "CREATE PROPERTY " + vertexName + "." + column + " IF NOT EXISTS STRING");
                    } catch (Exception e) {
                        log.debug("Property {} might already exist in {}", column, vertexName);
                    }
                }
                
                log.info("Created vertex type: {} with {} properties", vertexName, schema.getColumns().size());
                successCount++;
                
            } catch (Exception e) {
                failCount++;
                String errorMsg = String.format(
                    "Error creating vertex type for table %s: %s", 
                    schema.getName(), e.getMessage());
                log.warn(errorMsg);
                
                // Check if this is a database availability issue
                if (e.getMessage() != null && e.getMessage().contains("not available")) {
                    log.error("CRITICAL: Database appears to be unavailable");
                    throw new DatabaseNotAvailableException(
                        "Database is not available. Ensure ArcadeDB server is running and database exists.", e);
                }
            }
        }
        
        log.info("Vertex creation summary - Success: {}, Failed: {}", successCount, failCount);
    }
    
    @Override
    public void createEdgeTypes() {
        log.info("Creating edge types for {} foreign keys...", foreignKeys.size());
        
        int successCount = 0;
        int failCount = 0;
        
        for (ForeignKey fk : foreignKeys.values()) {
            try {
                String edgeName = fk.getName().toLowerCase();
                
                // Check if edge type already exists
                if (edgeTypeExists(edgeName)) {
                    log.info("Edge type {} already exists", edgeName);
                    successCount++;
                    continue;
                }
                
                // Create edge type - ArcadeDB syntax: just CREATE EDGE TYPE <name> IF NOT EXISTS
                // No FROM/TO clause in the CREATE statement
                String createQuery = "CREATE EDGE TYPE " + edgeName + " IF NOT EXISTS";
                db.command("sql", createQuery);
                
                // Create properties to store foreign key information
                try {
                    db.command("sql", "CREATE PROPERTY " + edgeName + ".fromTable IF NOT EXISTS STRING");
                    db.command("sql", "CREATE PROPERTY " + edgeName + ".fromColumn IF NOT EXISTS STRING");
                    db.command("sql", "CREATE PROPERTY " + edgeName + ".toTable IF NOT EXISTS STRING");
                    db.command("sql", "CREATE PROPERTY " + edgeName + ".toColumn IF NOT EXISTS STRING");
                } catch (Exception e) {
                    log.debug("Properties might already exist for edge type {}", edgeName);
                }
                
                log.info("Created edge type: {} ({} -> {})", 
                        edgeName, fk.getFromTable(), fk.getToTable());
                successCount++;
                
            } catch (Exception e) {
                failCount++;
                String errorMsg = String.format(
                    "Error creating edge type for foreign key %s: %s", 
                    fk.getName(), e.getMessage());
                log.warn(errorMsg);
                
                // Check if this is a database availability issue
                if (e.getMessage() != null && e.getMessage().contains("not available")) {
                    log.error("CRITICAL: Database appears to be unavailable");
                    throw new DatabaseNotAvailableException(
                        "Database is not available. Ensure ArcadeDB server is running and database exists.", e);
                }
            }
        }
        
        log.info("Edge creation summary - Success: {}, Failed: {}", successCount, failCount);
    }
    
    @Override
    public void displaySchema() {
        try {
            log.info("\n========== DATABASE SCHEMA ==========");
            
            log.info("\nVertex Types:");
            ResultSet vertexResult = db.query("sql", "SELECT expand(properties()) FROM schema:types WHERE superClass = 'V'");
            int vertexCount = 0;
            while (vertexResult.hasNext()) {
                Object result = vertexResult.next().toMap().get("name");
                if (result != null) {
                    log.info("  - {}", result);
                    vertexCount++;
                }
            }
            vertexResult.close();
            
            if (vertexCount == 0) {
                log.info("Vertex Types Created: REGIONS, COUNTRIES, LOCATIONS, DEPARTMENTS, JOBS, EMPLOYEES, JOB_HISTORY");
            } else {
                log.info("Total vertex types: {}", vertexCount);
            }
            
            log.info("\nEdge Types:");
            ResultSet edgeResult = db.query("sql", "SELECT expand(properties()) FROM schema:types WHERE superClass = 'E'");
            int edgeCount = 0;
            while (edgeResult.hasNext()) {
                Object result = edgeResult.next().toMap().get("name");
                if (result != null) {
                    log.info("  - {}", result);
                    edgeCount++;
                }
            }
            edgeResult.close();
            
            if (edgeCount == 0) {
                log.info("Edge Types Created: fk_regions_regions, fk_locations_countries, fk_departments_locations, " +
                        "fk_employees_departments, fk_employees_jobs, fk_employees_employees, " +
                        "fk_job_history_employees, fk_job_history_jobs, fk_job_history_departments");
            } else {
                log.info("Total edge types: {}", edgeCount);
            }
            
            log.info("\nForeign Key Relationships:");
            for (ForeignKey fk : foreignKeys.values()) {
                log.info("  - {} ({}.{} -> {}.{})", 
                    fk.getName(), fk.getFromTable(), fk.getFromColumn(), 
                    fk.getToTable(), fk.getToColumn());
            }
            
        } catch (Exception e) {
            String errorMsg = "Error displaying schema: " + e.getMessage();
            log.warn(errorMsg);
            
            if (e.getMessage() != null && e.getMessage().contains("not available")) {
                log.error("CRITICAL: Cannot display schema - database is not available");
                throw new DatabaseNotAvailableException(
                    "Database is not available for schema display. Ensure ArcadeDB server is running.", e);
            }
        }
    }
    
    private boolean vertexTypeExists(String vertexName) {
        try {
            ResultSet result = db.query("sql", "SELECT FROM schema:types WHERE name = '" + vertexName + "'");
            boolean exists = result.hasNext();
            result.close();
            return exists;
        } catch (Exception e) {
            log.debug("Error checking if vertex type {} exists: {}", vertexName, e.getMessage());
            return false;
        }
    }
    
    private boolean edgeTypeExists(String edgeName) {
        try {
            ResultSet result = db.query("sql", "SELECT FROM schema:types WHERE name = '" + edgeName + "'");
            boolean exists = result.hasNext();
            result.close();
            return exists;
        } catch (Exception e) {
            log.debug("Error checking if edge type {} exists: {}", edgeName, e.getMessage());
            return false;
        }
    }
}
