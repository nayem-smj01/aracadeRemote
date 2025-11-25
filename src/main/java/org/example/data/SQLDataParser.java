package org.example.data;

import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parser for extracting INSERT statements from SQL dump files
 * Extracts vertex data and relationship data
 */
@Slf4j
public class SQLDataParser {
    
    private String sqlContent;
    
    public SQLDataParser() {
        loadSQLFile();
    }
    
    private void loadSQLFile() {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                    getResourceAsStream("/HR_DUMP_SAMPLE.sql"),
                    StandardCharsets.UTF_8))) {
            
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            this.sqlContent = sb.toString();
            log.info("SQL data file loaded successfully");
            
        } catch (Exception e) {
            String errorMsg = "Error loading SQL data file: " + e.getMessage();
            log.error(errorMsg, e);
            throw new RuntimeException(errorMsg, e);
        }
    }
    
    private java.io.InputStream getResourceAsStream(String resource) {
        return SQLDataParser.class.getResourceAsStream(resource);
    }
    
    /**
     * Parse all INSERT statements for vertex data
     * @return Map of table names to list of records (as Map of column-value pairs)
     */
    public Map<String, List<Map<String, String>>> parseVertexData() {
        Map<String, List<Map<String, String>>> vertexData = new LinkedHashMap<>();
        
        // Pattern to match INSERT INTO statements
        // Matches: INSERT INTO HR.TABLE_NAME (col1, col2, ...) VALUES (val1, val2, ...)
        Pattern insertPattern = Pattern.compile(
            "INSERT INTO HR\\.(\\w+)\\s*\\(([^)]*)\\)\\s+VALUES\\s*\\(([^)]*)\\)",
            Pattern.CASE_INSENSITIVE);
        
        Matcher insertMatcher = insertPattern.matcher(sqlContent);
        int recordCount = 0;
        
        while (insertMatcher.find()) {
            String tableName = insertMatcher.group(1);
            String columnStr = insertMatcher.group(2);
            String valueStr = insertMatcher.group(3);
            
            List<Map<String, String>> tableRecords = vertexData.computeIfAbsent(tableName, k -> new ArrayList<>());
            
            // Parse columns and values
            Map<String, String> record = parseRecord(columnStr, valueStr);
            if (!record.isEmpty()) {
                tableRecords.add(record);
                recordCount++;
                log.debug("Parsed record for {}: {}", tableName, record.keySet());
            }
        }
        
        log.info("Parsed {} vertex records from {} tables", recordCount, vertexData.size());
        for (Map.Entry<String, List<Map<String, String>>> entry : vertexData.entrySet()) {
            log.info("Table {}: {} records", entry.getKey(), entry.getValue().size());
        }
        
        return vertexData;
    }
    
    /**
     * Parse a single INSERT record
     * @param columnStr comma-separated column names
     * @param valueStr comma-separated values (with quotes for strings)
     * @return Map of column name to value
     */
    private Map<String, String> parseRecord(String columnStr, String valueStr) {
        Map<String, String> record = new LinkedHashMap<>();
        
        // Parse columns
        String[] columns = columnStr.split(",");
        List<String> cols = new ArrayList<>();
        for (String col : columns) {
            cols.add(col.trim());
        }
        
        // Parse values - need to handle quoted strings and commas within them
        List<String> values = parseValues(valueStr);
        
        // Match columns to values
        for (int i = 0; i < cols.size() && i < values.size(); i++) {
            record.put(cols.get(i), values.get(i));
        }
        
        return record;
    }
    
    /**
     * Parse comma-separated values, handling quoted strings
     * @param valueStr the value string from INSERT statement
     * @return list of individual values
     */
    private List<String> parseValues(String valueStr) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        boolean inFunction = false;
        int parenDepth = 0;
        
        for (int i = 0; i < valueStr.length(); i++) {
            char c = valueStr.charAt(i);
            
            if (c == '\'' && (i == 0 || valueStr.charAt(i - 1) != '\\')) {
                inQuotes = !inQuotes;
                current.append(c);
            } else if (c == '(' && !inQuotes) {
                parenDepth++;
                inFunction = true;
                current.append(c);
            } else if (c == ')' && !inQuotes) {
                parenDepth--;
                current.append(c);
                if (parenDepth == 0) {
                    inFunction = false;
                }
            } else if (c == ',' && !inQuotes && !inFunction) {
                String val = current.toString().trim();
                values.add(val);
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }
        
        if (current.length() > 0) {
            values.add(current.toString().trim());
        }
        
        return values;
    }
    
    /**
     * Get the SQL content
     * @return the loaded SQL file content
     */
    public String getSQLContent() {
        return sqlContent;
    }
}
