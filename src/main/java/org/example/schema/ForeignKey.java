package org.example.schema;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

/**
 * Data class representing a foreign key relationship
 * 
 * Uses Lombok annotations to reduce boilerplate:
 * - @AllArgsConstructor: Generates constructor with all fields
 * - @Getter: Generates getter methods for all fields
 * - @ToString: Generates toString() method
 */
@AllArgsConstructor
@Getter
@ToString
public class ForeignKey {
    private String name;
    private String fromTable;
    private String fromColumn;
    private String toTable;
    private String toColumn;
}
