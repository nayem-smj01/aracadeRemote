package org.example.schema;

import java.util.ArrayList;
import java.util.List;

/**
 * Data class representing a database table schema
 */
public class TableSchema {
    private String name;
    private List<String> columns;
    private String primaryKey;
    
    public TableSchema(String name) {
        this.name = name;
        this.columns = new ArrayList<>();
    }
    
    public String getName() {
        return name;
    }
    
    public List<String> getColumns() {
        return columns;
    }
    
    public void addColumn(String column) {
        columns.add(column);
    }
    
    public String getPrimaryKey() {
        return primaryKey;
    }
    
    public void setPrimaryKey(String primaryKey) {
        this.primaryKey = primaryKey;
    }
    
    @Override
    public String toString() {
        return "TableSchema{" +
                "name='" + name + '\'' +
                ", columns=" + columns.size() +
                ", primaryKey='" + primaryKey + '\'' +
                '}';
    }
}
