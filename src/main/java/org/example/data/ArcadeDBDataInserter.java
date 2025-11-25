package org.example.data;

import com.arcadedb.remote.RemoteDatabase;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * ArcadeDB implementation of DataInserter
 * Inserts vertex and edge records into ArcadeDB
 * Creates types if they don't exist
 */
@Slf4j
public class ArcadeDBDataInserter implements DataInserter {
    
    private RemoteDatabase db;
    private int vertexInsertCount = 0;
    private int edgeInsertCount = 0;
    private Map<String, Integer> tableInsertCounts = new LinkedHashMap<>();
    
    public ArcadeDBDataInserter(RemoteDatabase db) {
        this.db = db;
    }
    
    @Override
    public int insertVertexRecords(Map<String, List<Map<String, String>>> tableData) {
        vertexInsertCount = 0;
        
        for (Map.Entry<String, List<Map<String, String>>> entry : tableData.entrySet()) {
            String tableName = entry.getKey();
            List<Map<String, String>> records = entry.getValue();
            
            // Deduplicate records by tracking seen primary key combinations
            Set<String> seenRecords = new HashSet<>();
            int tableCount = 0;
            int duplicateCount = 0;
            
            for (Map<String, String> record : records) {
                try {
                    // Create a unique key from all fields to detect duplicates
                    String recordKey = record.toString();
                    
                    if (seenRecords.contains(recordKey)) {
                        log.warn("Skipping duplicate record in {} (detected via content hash)", tableName);
                        duplicateCount++;
                        continue;
                    }
                    
                    seenRecords.add(recordKey);
                    
                    // Ensure vertex type exists
                    ensureVertexTypeExists(tableName);
                    
                    // Insert the record
                    insertVertex(tableName, record);
                    tableCount++;
                    vertexInsertCount++;
                    
                } catch (Exception e) {
                    log.warn("Failed to insert record into {}: {}", tableName, e.getMessage());
                }
            }
            
            tableInsertCounts.put(tableName, tableCount);
            if (tableCount > 0) {
                log.info("Inserted {} records into vertex type {}", tableCount, tableName);
            }
            if (duplicateCount > 0) {
                log.warn("Skipped {} duplicate records in {}", duplicateCount, tableName);
            }
        }
        
        log.info("Vertex insertion summary - Total: {} records inserted", vertexInsertCount);
        return vertexInsertCount;
    }
    
    @Override
    public int insertEdgeRecords(Map<String, List<Map<String, String>>> relationshipData) {
        edgeInsertCount = 0;
        
        for (Map.Entry<String, List<Map<String, String>>> entry : relationshipData.entrySet()) {
            String relationshipName = entry.getKey();
            List<Map<String, String>> records = entry.getValue();
            
            // Deduplicate edges by tracking seen relationships
            Set<String> seenEdges = new HashSet<>();
            int edgeCount = 0;
            int duplicateCount = 0;
            
            for (Map<String, String> record : records) {
                try {
                    // Create unique edge key to detect duplicates
                    String fromTable = record.get("from_table");
                    String fromValue = record.get("from_value");
                    String toTable = record.get("to_table");
                    String toValue = record.get("to_value");
                    
                    String edgeKey = fromTable + ":" + fromValue + "->" + toTable + ":" + toValue;
                    
                    if (seenEdges.contains(edgeKey)) {
                        log.debug("Skipping duplicate edge in {} ({})", relationshipName, edgeKey);
                        duplicateCount++;
                        continue;
                    }
                    
                    seenEdges.add(edgeKey);
                    
                    // Ensure edge type exists
                    ensureEdgeTypeExists(relationshipName);
                    
                    // Create edge between vertices
                    insertEdge(relationshipName, record);
                    edgeCount++;
                    edgeInsertCount++;
                    
                } catch (Exception e) {
                    log.warn("Failed to insert edge for {}: {}", relationshipName, e.getMessage());
                }
            }
            
            if (edgeCount > 0) {
                log.info("Inserted {} edges for relationship {}", edgeCount, relationshipName);
            }
            if (duplicateCount > 0) {
                log.warn("Skipped {} duplicate edges in {}", duplicateCount, relationshipName);
            }
        }
        
        log.info("Edge insertion summary - Total: {} edges inserted", edgeInsertCount);
        return edgeInsertCount;
    }
    
    /**
     * Ensure vertex type exists, create if necessary
     */
    private void ensureVertexTypeExists(String typeName) {
        try {
            // Try to create vertex type - use IF NOT EXISTS to avoid errors
            db.command("sql", "CREATE VERTEX TYPE " + typeName + " IF NOT EXISTS");
            log.debug("Ensured vertex type exists: {}", typeName);
        } catch (Exception e) {
            log.warn("Note: Vertex type {} may already exist or error occurred: {}", typeName, e.getMessage());
        }
    }
    
    /**
     * Ensure edge type exists, create if necessary
     */
    private void ensureEdgeTypeExists(String edgeTypeName) {
        try {
            // Try to create edge type - use IF NOT EXISTS to avoid errors
            db.command("sql", "CREATE EDGE TYPE " + edgeTypeName + " IF NOT EXISTS");
            log.debug("Ensured edge type exists: {}", edgeTypeName);
        } catch (Exception e) {
            log.warn("Note: Edge type {} may already exist or error occurred: {}", edgeTypeName, e.getMessage());
        }
    }
    
    /**
     * Insert a vertex record
     */
    private void insertVertex(String typeName, Map<String, String> record) {
        StringBuilder query = new StringBuilder("CREATE VERTEX ");
        query.append(typeName).append(" SET ");
        
        List<String> setParts = new ArrayList<>();
        for (Map.Entry<String, String> field : record.entrySet()) {
            String columnName = field.getKey();
            String value = field.getValue();
            
            // Handle NULL values
            if ("NULL".equalsIgnoreCase(value)) {
                setParts.add(columnName + " = null");
            } else if (value.startsWith("'") && value.endsWith("'")) {
                // String value - keep quotes
                setParts.add(columnName + " = " + value);
            } else if (value.toUpperCase().startsWith("TO_DATE")) {
                // Date function - convert to string representation
                String dateStr = extractDateValue(value);
                setParts.add(columnName + " = '" + dateStr + "'");
            } else {
                // Numeric or other value
                setParts.add(columnName + " = " + value);
            }
        }
        
        query.append(String.join(", ", setParts));
        
        try {
            db.command("sql", query.toString());
            log.debug("Inserted vertex into {}: {}", typeName, record.keySet());
        } catch (Exception e) {
            log.warn("Error inserting vertex: {}", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Insert an edge record connecting two vertices
     * Avoids duplicates by checking if edge already exists before creation
     */
    private void insertEdge(String edgeTypeName, Map<String, String> record) {
        try {
            String fromTable = record.get("from_table");
            String fromColumn = record.get("from_column");
            String fromValue = record.get("from_value");
            String toTable = record.get("to_table");
            String toColumn = record.get("to_column");
            String toValue = record.get("to_value");
            
            // First check if this edge already exists to avoid duplicates
            String checkEdgeQuery = String.format(
                "SELECT COUNT(*) as count FROM %s WHERE out().%s = '%s' AND in().%s = '%s'",
                edgeTypeName, toColumn, toValue, fromColumn, fromValue);
            
            try {
                var result = db.query("sql", checkEdgeQuery);
                if (result.hasNext()) {
                    var record_result = result.next();
                    long existingEdgeCount = record_result.getProperty("count") != null ? 
                        ((Number) record_result.getProperty("count")).longValue() : 0;
                    
                    if (existingEdgeCount > 0) {
                        log.debug("Edge {} already exists from {} to {}, skipping duplicate", 
                                 edgeTypeName, fromTable + ":" + fromValue, toTable + ":" + toValue);
                        return;
                    }
                }
            } catch (Exception e) {
                // If check fails, proceed with creation attempt
                log.debug("Could not check for existing edge: {}", e.getMessage());
            }
            
            // Build query to create edge between vertices matching the FK relationship
            String createEdgeQuery = String.format(
                "CREATE EDGE %s FROM (SELECT FROM %s WHERE %s = '%s') TO (SELECT FROM %s WHERE %s = '%s')", 
                edgeTypeName, fromTable, fromColumn, fromValue, toTable, toColumn, toValue);
            
            db.command("sql", createEdgeQuery);
            log.debug("Created edge {} from {} to {}", edgeTypeName, 
                     fromTable + "." + fromValue, toTable + "." + toValue);
            
        } catch (Exception e) {
            log.warn("Note: Edge insertion skipped (vertices may not exist): {}", e.getMessage());
        }
    }
    
    /**
     * Extract date value from TO_DATE function call
     */
    private String extractDateValue(String dateFunction) {
        // Extract the date string from TO_DATE('17-JUN-1987','DD-MON-YYYY')
        Pattern datePattern = Pattern.compile("TO_DATE\\('([^']+)'");
        Matcher matcher = datePattern.matcher(dateFunction);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return dateFunction;
    }
    
    @Override
    public String getInsertionSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("\n========== DATA INSERTION SUMMARY ==========\n");
        summary.append("Total Vertices Inserted: ").append(vertexInsertCount).append("\n");
        summary.append("Total Edges Inserted: ").append(edgeInsertCount).append("\n");
        summary.append("\nVertices by Table:\n");
        
        for (Map.Entry<String, Integer> entry : tableInsertCounts.entrySet()) {
            summary.append("  ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }
        
        summary.append("==========================================\n");
        return summary.toString();
    }
}
