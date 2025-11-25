package org.example.data;

import lombok.extern.slf4j.Slf4j;
import org.example.schema.ForeignKey;

import java.util.*;

/**
 * Generates edge relationship records from foreign key definitions and vertex data
 * Matches foreign key constraints with actual vertex records to create edges
 */
@Slf4j
public class EdgeRelationshipBuilder {
    
    private Map<String, List<Map<String, String>>> vertexData;
    private Map<String, ForeignKey> foreignKeys;
    
    public EdgeRelationshipBuilder(Map<String, List<Map<String, String>>> vertexData, 
                                  Map<String, ForeignKey> foreignKeys) {
        this.vertexData = vertexData;
        this.foreignKeys = foreignKeys;
    }
    
    /**
     * Build edge records from foreign key relationships
     * @return Map of edge type names to list of edge records
     */
    public Map<String, List<Map<String, String>>> buildEdgeRecords() {
        Map<String, List<Map<String, String>>> edgeRecords = new LinkedHashMap<>();
        
        for (Map.Entry<String, ForeignKey> fkEntry : foreignKeys.entrySet()) {
            ForeignKey fk = fkEntry.getValue();
            String edgeTypeName = fk.getName().toLowerCase();
            
            List<Map<String, String>> edges = generateEdgesForForeignKey(fk);
            if (!edges.isEmpty()) {
                edgeRecords.put(edgeTypeName, edges);
                log.info("Generated {} edges for foreign key {}", edges.size(), fk.getName());
            }
        }
        
        log.info("Total edge records generated: {}", edgeRecords.values().stream().mapToLong(List::size).sum());
        return edgeRecords;
    }
    
    /**
     * Generate edge records for a specific foreign key relationship
     * Creates only ONE edge per unique source-target vertex pair (no duplicates)
     */
    private List<Map<String, String>> generateEdgesForForeignKey(ForeignKey fk) {
        List<Map<String, String>> edges = new ArrayList<>();
        Set<String> uniqueEdges = new HashSet<>();  // Track unique edges to avoid duplicates
        
        String fromTable = fk.getFromTable();
        String fromColumn = fk.getFromColumn();
        String toTable = fk.getToTable();
        String toColumn = fk.getToColumn();
        
        // Get records from the source table (the table with the FK)
        List<Map<String, String>> fromRecords = vertexData.get(fromTable);
        if (fromRecords == null || fromRecords.isEmpty()) {
            log.debug("No records found for source table: {}", fromTable);
            return edges;
        }
        
        // Get records from the target table (the referenced table)
        List<Map<String, String>> toRecords = vertexData.get(toTable);
        if (toRecords == null || toRecords.isEmpty()) {
            log.debug("No records found for target table: {}", toTable);
            return edges;
        }
        
        // Create a set of unique target key values (for deduplication)
        Set<String> targetKeyValues = new HashSet<>();
        for (Map<String, String> record : toRecords) {
            String keyValue = record.get(toColumn);
            if (keyValue != null && !keyValue.isEmpty()) {
                targetKeyValues.add(keyValue);
            }
        }
        
        // For each record in the source table, find matching target record and create edge
        // But only create ONE edge per unique foreign key value (avoid duplicates)
        for (Map<String, String> fromRecord : fromRecords) {
            String foreignKeyValue = fromRecord.get(fromColumn);
            
            // Skip null/empty foreign keys
            if (foreignKeyValue == null || foreignKeyValue.isEmpty() || "NULL".equalsIgnoreCase(foreignKeyValue)) {
                continue;
            }
            
            // Check if target exists and edge not already created
            if (targetKeyValues.contains(foreignKeyValue)) {
                // Create unique edge identifier to avoid duplicates
                String edgeId = foreignKeyValue;  // Same FK value = same edge
                
                if (!uniqueEdges.contains(edgeId)) {
                    uniqueEdges.add(edgeId);
                    
                    // Create edge record with source and target value references
                    Map<String, String> edgeRecord = new LinkedHashMap<>();
                    edgeRecord.put("from_table", fromTable);
                    edgeRecord.put("from_column", fromColumn);
                    edgeRecord.put("from_value", foreignKeyValue);
                    edgeRecord.put("to_table", toTable);
                    edgeRecord.put("to_column", toColumn);
                    edgeRecord.put("to_value", foreignKeyValue);
                    
                    edges.add(edgeRecord);
                }
            }
        }
        
        log.debug("Foreign key {} -> {}: {} unique edges generated (deduplicated)", 
                 fromTable + "." + fromColumn, toTable + "." + toColumn, edges.size());
        
        return edges;
    }
}
