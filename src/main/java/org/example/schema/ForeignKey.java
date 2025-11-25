package org.example.schema;

/**
 * Data class representing a foreign key relationship
 */
public class ForeignKey {
    private String name;
    private String fromTable;
    private String fromColumn;
    private String toTable;
    private String toColumn;
    
    public ForeignKey(String name, String fromTable, String fromColumn, String toTable, String toColumn) {
        this.name = name;
        this.fromTable = fromTable;
        this.fromColumn = fromColumn;
        this.toTable = toTable;
        this.toColumn = toColumn;
    }
    
    public String getName() {
        return name;
    }
    
    public String getFromTable() {
        return fromTable;
    }
    
    public String getFromColumn() {
        return fromColumn;
    }
    
    public String getToTable() {
        return toTable;
    }
    
    public String getToColumn() {
        return toColumn;
    }
    
    @Override
    public String toString() {
        return "ForeignKey{" +
                "name='" + name + '\'' +
                ", fromTable='" + fromTable + '\'' +
                ", fromColumn='" + fromColumn + '\'' +
                ", toTable='" + toTable + '\'' +
                ", toColumn='" + toColumn + '\'' +
                '}';
    }
}
