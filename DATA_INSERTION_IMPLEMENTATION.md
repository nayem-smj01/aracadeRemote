# ArcadeDB HR Schema Project - Data Insertion Implementation

## Overview
This document describes the data insertion module added to the ArcadeDB HR Schema project. The module parses INSERT statements from the HR_DUMP_SAMPLE.sql file and inserts records into ArcadeDB vertices and edges.

## Architecture

### New Packages
- `org.example.data` - Data insertion and parsing module

### New Classes

#### 1. **DataInserter Interface** (`org.example.data.DataInserter`)
Defines the contract for data insertion operations:
- `insertVertexRecords()` - Insert vertex data from parsed records
- `insertEdgeRecords()` - Insert edge data (relationships)
- `getInsertionSummary()` - Get statistics about inserted data

#### 2. **SQLDataParser** (`org.example.data.SQLDataParser`)
Parses INSERT statements from SQL dump file:
- Extracts table names, column names, and values
- Handles quoted strings, NULL values, and functions (e.g., TO_DATE)
- Returns structured data as `Map<TableName, List<Map<ColumnName, Value>>>`

**Key Features:**
- Supports multi-line SQL INSERT statements
- Handles quoted strings and special characters
- Parses complex value expressions (dates, functions)
- Separates values correctly even with commas in parentheses

**Data Flow:**
```
HR_DUMP_SAMPLE.sql 
  → loadSQLFile() 
  → parseVertexData() 
  → Map<TableName, List<Records>>
```

#### 3. **ArcadeDBDataInserter** (`org.example.data.ArcadeDBDataInserter`)
Implements DataInserter for ArcadeDB:

**Features:**
- Automatically creates vertex types if they don't exist using `CREATE VERTEX TYPE IF NOT EXISTS`
- Automatically creates edge types if they don't exist
- Inserts records with proper SQL escaping and type handling
- Handles NULL values, string values, numeric values, and date functions
- Tracks insertion statistics by table

**Insertion Process:**
```
1. Verify vertex type exists (create if needed)
2. Build INSERT statement with proper field values
3. Execute CREATE VERTEX command
4. Track success/failure counts
```

**Special Value Handling:**
- `NULL` → converted to SQL null
- `'string'` → kept as quoted string
- `TO_DATE('17-JUN-1987','DD-MON-YYYY')` → extracted as '17-JUN-1987'
- Numeric values → inserted as-is

## Integration

### Updated: ArcadeDBClient.java
Added data insertion workflow after schema initialization:

```
1. Parse SQL schemas (tables, columns, FKs)
2. Connect to ArcadeDB database
3. Initialize schema (create vertex/edge types)
4. Parse INSERT data from dump file
5. Insert vertex records
6. Display insertion summary
```

## Usage

### Basic Flow
```java
// 1. Parse data from SQL file
SQLDataParser dataParser = new SQLDataParser();
Map<String, List<Map<String, String>>> vertexData = dataParser.parseVertexData();

// 2. Create inserter with database connection
DataInserter dataInserter = new ArcadeDBDataInserter(database);

// 3. Insert records
dataInserter.insertVertexRecords(vertexData);

// 4. Get summary
log.info(dataInserter.getInsertionSummary());
```

## Error Handling

- **Type Creation**: Uses `IF NOT EXISTS` clause to prevent errors if types already exist
- **Record Insertion**: Logs warnings for individual record failures but continues processing
- **Value Parsing**: Gracefully handles various data formats and functions

## Current Implementation Status

✅ **Complete:**
- SQL data parsing from dump file
- Vertex record insertion
- Automatic vertex type creation
- Statistics tracking
- Integration with ArcadeDBClient

⚠️ **Planned Enhancements:**
- Edge insertion based on foreign key relationships
- Batch insertion optimization
- Transaction management
- Data validation before insertion
- Duplicate detection and updates

## Data Parsed from HR_DUMP_SAMPLE.sql

### Supported Tables
- REGIONS (2 columns)
- COUNTRIES (3 columns)
- LOCATIONS (6 columns)
- DEPARTMENTS (4 columns)
- JOBS (4 columns)
- EMPLOYEES (11 columns)
- JOB_HISTORY (5 columns)

### Sample Records from Dump
```sql
INSERT INTO HR.REGIONS (REGION_ID, REGION_NAME) VALUES (1, 'Europe');
INSERT INTO HR.EMPLOYEES (EMPLOYEE_ID, FIRST_NAME, LAST_NAME, ...) 
  VALUES (100, 'Steven', 'King', ...);
```

## Testing

### Build
```bash
.\gradlew.bat clean build
```

### Run
```bash
.\gradlew.bat run
```

### Expected Output
```
========== HR Schema Initialization ==========
========== Data Insertion Starting ==========
Inserted X records into vertex type TABLE_NAME
========== DATA INSERTION SUMMARY ==========
Total Vertices Inserted: X
Total Edges Inserted: 0
```

## Design Patterns Applied

1. **Factory Pattern** - DatabaseFactory creates database connections
2. **Strategy Pattern** - DataInserter allows different insertion strategies
3. **Dependency Injection** - Components depend on interfaces, not concrete classes
4. **Template Method** - SQLDataParser provides reusable parsing logic

## SOLID Principles Adherence

- **S (Single Responsibility)**: Each class has one reason to change
- **O (Open/Closed)**: Can extend with new DataInserter implementations
- **L (Liskov Substitution)**: DataInserter implementations are interchangeable
- **I (Interface Segregation)**: DataInserter interface is focused and minimal
- **D (Dependency Inversion)**: Depends on DataInserter interface, not implementation
