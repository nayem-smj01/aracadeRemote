package org.example.data;

import java.util.List;
import java.util.Map;

/**
 * Interface for inserting data into database
 * Supports vertex and edge insertion from parsed records
 */
public interface DataInserter {
    
    /**
     * Insert all vertex records from parsed data
     * @param tableData Map of table names to records
     * @return number of records inserted
     */
    int insertVertexRecords(Map<String, List<Map<String, String>>> tableData);
    
    /**
     * Insert all edge records (relationships) from parsed data
     * @param relationshipData Map of relationship names to records
     * @return number of edges inserted
     */
    int insertEdgeRecords(Map<String, List<Map<String, String>>> relationshipData);
    
    /**
     * Get insertion statistics
     * @return summary of insertion results
     */
    String getInsertionSummary();
}
