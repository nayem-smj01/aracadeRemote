package org.example.schema;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import java.util.ArrayList;
import java.util.List;

/**
 * Data class representing a database table schema
 * 
 * Uses Lombok annotations to reduce boilerplate:
 * - @Getter: Generates getter methods for all fields
 * - @Setter: Generates setter methods for all fields
 * - @ToString: Generates toString() method
 */
@Getter
@Setter
@ToString
public class TableSchema {
    private String name;
    private List<String> columns;
    private String primaryKey;
    
    public TableSchema(String name) {
        this.name = name;
        this.columns = new ArrayList<>();
    }
    
    public void addColumn(String column) {
        columns.add(column);
    }
}
