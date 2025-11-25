package org.example.parser;

import org.example.schema.TableSchema;
import org.example.schema.ForeignKey;

import java.util.Map;

/**
 * Interface for parsing SQL files
 * Follows Interface Segregation Principle
 */
public interface SQLParser {
    /**
     * Parse SQL file and extract schema information
     * @return Map of table name to TableSchema
     */
    Map<String, TableSchema> parseTableSchemas();
    
    /**
     * Parse SQL file and extract foreign key information
     * @return Map of foreign key name to ForeignKey
     */
    Map<String, ForeignKey> parseForeignKeys();
}
