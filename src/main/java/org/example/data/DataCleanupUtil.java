package org.example.data;

import com.arcadedb.remote.RemoteDatabase;
import lombok.extern.slf4j.Slf4j;

import java.util.Set;

/**
 * Utility for cleaning up (truncating) all vertices and edges
 * Useful for reloading data or resetting the database state
 */
@Slf4j
public class DataCleanupUtil {
    
    private RemoteDatabase db;
    
    // Standard HR schema vertex types
    private static final Set<String> VERTEX_TYPES = Set.of(
        "REGIONS", "COUNTRIES", "LOCATIONS", "DEPARTMENTS", "JOBS", "EMPLOYEES", "JOB_HISTORY"
    );
    
    // Standard HR schema edge types
    private static final Set<String> EDGE_TYPES = Set.of(
        "fk_regions_regions",
        "fk_locations_countries",
        "fk_departments_locations",
        "fk_employees_departments",
        "fk_employees_jobs",
        "fk_employees_employees",
        "fk_job_history_employees",
        "fk_job_history_jobs",
        "fk_job_history_departments"
    );
    
    public DataCleanupUtil(RemoteDatabase db) {
        this.db = db;
    }
    
    /**
     * Truncate all edges and vertices from the database
     * This will delete all data but keep the type definitions
     */
    public void truncateAllData() {
        log.info("========== Data Cleanup Starting ==========");
        
        try {
            // First truncate all edges to avoid foreign key constraints
            truncateAllEdges();
            
            // Then truncate all vertices
            truncateAllVertices();
            
            log.info("========== Data Cleanup Complete ==========");
        } catch (Exception e) {
            log.error("Error during data cleanup: {}", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Truncate all edge records
     */
    private void truncateAllEdges() {
        log.info("Truncating all edges...");
        
        for (String edgeType : EDGE_TYPES) {
            try {
                // Use DELETE to remove all edges of this type
                String deleteQuery = "DELETE FROM " + edgeType;
                db.command("sql", deleteQuery);
                log.debug("Truncated edge type: {}", edgeType);
            } catch (Exception e) {
                log.warn("Could not truncate edge type {}: {}", edgeType, e.getMessage());
            }
        }
        
        log.info("All edges truncated successfully");
    }
    
    /**
     * Truncate all vertex records
     */
    private void truncateAllVertices() {
        log.info("Truncating all vertices...");
        
        for (String vertexType : VERTEX_TYPES) {
            try {
                // Use DELETE to remove all vertices of this type
                String deleteQuery = "DELETE FROM " + vertexType;
                db.command("sql", deleteQuery);
                log.debug("Truncated vertex type: {}", vertexType);
            } catch (Exception e) {
                log.warn("Could not truncate vertex type {}: {}", vertexType, e.getMessage());
            }
        }
        
        log.info("All vertices truncated successfully");
    }
    
    /**
     * Drop all edge types (more aggressive than truncate)
     */
    public void dropAllEdgeTypes() {
        log.info("Dropping all edge types...");
        
        for (String edgeType : EDGE_TYPES) {
            try {
                String dropQuery = "DROP TYPE " + edgeType + " UNSAFE";
                db.command("sql", dropQuery);
                log.debug("Dropped edge type: {}", edgeType);
            } catch (Exception e) {
                log.warn("Could not drop edge type {}: {}", edgeType, e.getMessage());
            }
        }
        
        log.info("All edge types dropped");
    }
    
    /**
     * Drop all vertex types (more aggressive than truncate)
     */
    public void dropAllVertexTypes() {
        log.info("Dropping all vertex types...");
        
        for (String vertexType : VERTEX_TYPES) {
            try {
                String dropQuery = "DROP TYPE " + vertexType + " UNSAFE";
                db.command("sql", dropQuery);
                log.debug("Dropped vertex type: {}", vertexType);
            } catch (Exception e) {
                log.warn("Could not drop vertex type {}: {}", vertexType, e.getMessage());
            }
        }
        
        log.info("All vertex types dropped");
    }
    
    /**
     * Complete reset - drop all types (will be recreated on reload)
     */
    public void completeReset() {
        log.info("========== Complete Database Reset Starting ==========");
        
        try {
            // Drop edges first (they reference vertices)
            dropAllEdgeTypes();
            
            // Then drop vertices
            dropAllVertexTypes();
            
            log.info("========== Complete Database Reset Complete ==========");
        } catch (Exception e) {
            log.error("Error during complete reset: {}", e.getMessage());
            throw e;
        }
    }
}
