package org.example.parser;

import org.example.schema.ForeignKey;
import org.example.schema.TableSchema;
import org.example.exception.SQLFileLoadException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Implementation of SQLParser for HR schema SQL files
 * Follows Single Responsibility Principle - only handles parsing
 */
public class HRSQLParser implements SQLParser {
    
    private static final Logger log = LoggerFactory.getLogger(HRSQLParser.class);
    
    private String sqlContent;
    
    public HRSQLParser() {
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
            log.info("SQL file loaded successfully");
            
        } catch (NullPointerException e) {
            String errorMsg = "SQL file '/HR_DUMP_SAMPLE.sql' not found in resources. " +
                            "Please ensure the file is in the classpath (e.g., src/main/resources/)";
            log.error(errorMsg, e);
            throw new SQLFileLoadException(errorMsg, e);
        } catch (Exception e) {
            String errorMsg = "Error loading SQL file: " + e.getMessage();
            log.error(errorMsg, e);
            throw new SQLFileLoadException(errorMsg, e);
        }
    }
    
    private java.io.InputStream getResourceAsStream(String resource) {
        return HRSQLParser.class.getResourceAsStream(resource);
    }
    
    @Override
    public Map<String, TableSchema> parseTableSchemas() {
        Map<String, TableSchema> tableSchemas = new LinkedHashMap<>();
        
        // Extract table definitions - match from CREATE TABLE to ) SEGMENT
        Pattern createTablePattern = Pattern.compile(
            "CREATE TABLE \"HR\"\\.\"(\\w+)\"\\s*\\((.*?)\\)\\s+SEGMENT",
            Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
        
        Matcher createTableMatcher = createTablePattern.matcher(sqlContent);
        while (createTableMatcher.find()) {
            String tableName = createTableMatcher.group(1);
            String columnDefs = createTableMatcher.group(2);
            
            TableSchema schema = new TableSchema(tableName);
            extractColumns(schema, columnDefs);
            tableSchemas.put(tableName, schema);
            
            log.debug("Parsed table: {} with {} columns", tableName, schema.getColumns().size());
        }
        
        // Extract primary keys
        extractPrimaryKeys(tableSchemas);
        
        log.info("Parsed {} table schemas", tableSchemas.size());
        return tableSchemas;
    }
    
    @Override
    public Map<String, ForeignKey> parseForeignKeys() {
        Map<String, ForeignKey> foreignKeys = new LinkedHashMap<>();
        
        Pattern fkPattern = Pattern.compile(
            "ALTER TABLE \"HR\"\\.\"(\\w+)\".*?FOREIGN KEY\\s*\\(\"(\\w+)\"\\)\\s*" +
            "REFERENCES \"HR\"\\.\"(\\w+)\"\\s*\\(\"(\\w+)\"\\)",
            Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
        
        Matcher fkMatcher = fkPattern.matcher(sqlContent);
        while (fkMatcher.find()) {
            String fromTable = fkMatcher.group(1);
            String fromColumn = fkMatcher.group(2);
            String toTable = fkMatcher.group(3);
            String toColumn = fkMatcher.group(4);
            
            String fkName = "FK_" + fromTable + "_" + toTable;
            foreignKeys.put(fkName, new ForeignKey(fkName, fromTable, fromColumn, toTable, toColumn));
            
            log.debug("Parsed FK: {} ({}.{} -> {}.{})", 
                fkName, fromTable, fromColumn, toTable, toColumn);
        }
        
        log.info("Parsed {} foreign keys", foreignKeys.size());
        return foreignKeys;
    }
    
    private void extractColumns(TableSchema schema, String columnDefs) {
        // Remove trailing table options (SEGMENT, PCTFREE, INITRANS, etc.) 
        String cleanedDefs = columnDefs.replaceAll("(?i)SEGMENT.*", "").trim();
        
        Set<String> extractedColumns = new LinkedHashSet<>();
        
        // Use regex to find all quoted column definitions
        // Pattern matches: optional whitespace, quote, column name, quote, optional whitespace, non-quote char
        Pattern columnPattern = Pattern.compile("(?:^|,)\\s*\"([A-Z_][A-Z0-9_]*)\"\\s+[A-Z]", 
                                               Pattern.MULTILINE | Pattern.CASE_INSENSITIVE);
        
        Matcher matcher = columnPattern.matcher(cleanedDefs);
        while (matcher.find()) {
            String columnName = matcher.group(1);
            extractedColumns.add(columnName);
            log.debug("Extracted column: {}", columnName);
        }
        
        // Add all extracted columns to schema
        for (String col : extractedColumns) {
            schema.addColumn(col);
        }
        
        log.debug("Total columns extracted for table: {}", extractedColumns.size());
    }
    
    private void extractPrimaryKeys(Map<String, TableSchema> tableSchemas) {
        Pattern pkPattern = Pattern.compile(
            "ALTER TABLE \"HR\"\\.\"(\\w+)\".*?PRIMARY KEY\\s*\\(\"(\\w+)\"",
            Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
        
        Matcher pkMatcher = pkPattern.matcher(sqlContent);
        while (pkMatcher.find()) {
            String tableName = pkMatcher.group(1);
            String pkColumn = pkMatcher.group(2);
            
            if (tableSchemas.containsKey(tableName)) {
                tableSchemas.get(tableName).setPrimaryKey(pkColumn);
                log.debug("Set primary key for {}: {}", tableName, pkColumn);
            }
        }
    }
}
