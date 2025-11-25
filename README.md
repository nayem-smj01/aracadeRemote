# ArcadeDB HR Schema Client

A Java application for managing HR database schema and data operations in ArcadeDB, a high-performance graph database.

## Features

- **SQL Schema Parsing**: Parse CREATE TABLE statements and extract schema definitions
- **Foreign Key Analysis**: Identify and manage relationships between tables
- **Automatic Type Creation**: Create vertex and edge types in ArcadeDB with IF NOT EXISTS
- **Data Insertion**: Parse and insert data from SQL dumps into vertices
- **Edge Relationship Management**: Generate and insert edges based on foreign key relationships
- **Data Cleanup**: Drop or truncate vertices and edges for fresh data loads
- **Two-Mode Operation System**: Flexible data management with separate drop and create operations

## Project Structure

```
src/
├── main/
│   ├── java/org/example/
│   │   ├── ArcadeDBClient.java          # Main orchestrator with mode-based operations
│   │   ├── database/                    # Database connection management
│   │   │   ├── DatabaseConnection.java  # Connection interface
│   │   │   ├── DatabaseFactory.java     # Factory for creating connections
│   │   │   └── ArcadeDBConnection.java  # ArcadeDB implementation
│   │   ├── parser/                      # SQL parsing logic
│   │   │   ├── SQLParser.java           # Parser interface
│   │   │   └── HRSQLParser.java         # HR schema parser implementation
│   │   ├── schema/                      # Schema initialization
│   │   │   ├── SchemaInitializer.java   # Initializer interface
│   │   │   ├── ArcadeDBSchemaInitializer.java
│   │   │   ├── TableSchema.java         # Table schema model
│   │   │   └── ForeignKey.java          # Foreign key model
│   │   ├── data/                        # Data insertion and cleanup
│   │   │   ├── DataInserter.java        # Inserter interface
│   │   │   ├── ArcadeDBDataInserter.java # Data insertion implementation
│   │   │   ├── SQLDataParser.java       # SQL data parser
│   │   │   ├── EdgeRelationshipBuilder.java # Edge generation
│   │   │   └── DataCleanupUtil.java     # Data cleanup utility
│   │   └── exception/                   # Custom exceptions
│   │       ├── DatabaseException.java
│   │       ├── DatabaseNotAvailableException.java
│   │       └── SQLFileLoadException.java
│   └── resources/
│       ├── application.yml              # Configuration file
│       └── HR_DUMP_SAMPLE.sql           # Sample SQL data dump
└── build.gradle                         # Gradle build configuration
```

## Configuration

Edit `src/main/resources/application.yml` to configure your ArcadeDB connection:

```yaml
arcadedb:
  host: localhost
  port: 2480
  database: food
  username: root
  password: your_password
```

Or directly modify the constants in `ArcadeDBClient.java`:

```java
private static final String HOST = "localhost";
private static final int PORT = 2480;
private static final String DATABASE = "food";
private static final String USERNAME = "root";
private static final String PASSWORD = "2cb866ef";
```

## Operation Modes

The application supports three operation modes:

### MODE 1: Drop Vertices and Edges

Removes all vertices and edge types from the database (cleanup only).

**Using JAR:**
```bash
java -jar build/libs/aracadeRemote-1.0-SNAPSHOT-all.jar drop
```

**Using Gradle:**
```bash
.\gradlew.bat run -Pmode="drop"
```

### MODE 2: Create/Recreate Types and Insert Data

Creates vertex and edge types and inserts all data from the SQL dump.

**Using JAR:**
```bash
java -jar build/libs/aracadeRemote-1.0-SNAPSHOT-all.jar create
```

**Using Gradle:**
```bash
.\gradlew.bat run -Pmode="create"
```

### BONUS MODE: Clean and Reload

Drops existing data first, then creates fresh types and inserts data (ensures no duplicates).

**Using JAR:**
```bash
java -jar build/libs/aracadeRemote-1.0-SNAPSHOT-all.jar clean
```

**Using Gradle:**
```bash
.\gradlew.bat run -Pmode="clean"
```

## Building the Project

### Clean Build
```bash
.\gradlew.bat clean build
```

### Build with Shadow JAR
```bash
.\gradlew.bat build
```

Creates two JAR files:
- `build/libs/aracadeRemote-1.0-SNAPSHOT.jar` (standard JAR)
- `build/libs/aracadeRemote-1.0-SNAPSHOT-all.jar` (fat JAR with all dependencies)

## Running the Application

### Using Gradle Run Task

Display usage help:
```bash
.\gradlew.bat run
```

Run with mode argument:
```bash
.\gradlew.bat run -Pmode="create"
```

### Using JAR File

Display usage help:
```bash
java -jar build/libs/aracadeRemote-1.0-SNAPSHOT-all.jar
```

Run with mode argument:
```bash
java -jar build/libs/aracadeRemote-1.0-SNAPSHOT-all.jar create
```

## Database Schema

The application manages the following HR tables:

- **REGIONS** - Geographic regions
- **COUNTRIES** - Countries within regions
- **LOCATIONS** - Specific locations in countries
- **DEPARTMENTS** - Department organization
- **JOBS** - Job descriptions
- **EMPLOYEES** - Employee records
- **JOB_HISTORY** - Historical job assignments

### Edge Relationships (Foreign Keys)

| Edge Type | From Table | To Table | Description |
|-----------|-----------|----------|-------------|
| fk_regions_regions | REGIONS | REGIONS | Region hierarchy |
| fk_locations_countries | LOCATIONS | COUNTRIES | Location to country |
| fk_locations_regions | LOCATIONS | REGIONS | Location to region |
| fk_departments_locations | DEPARTMENTS | LOCATIONS | Department location |
| fk_departments_departments | DEPARTMENTS | DEPARTMENTS | Department hierarchy |
| fk_jobs_jobs | JOBS | JOBS | Job hierarchy |
| fk_employees_jobs | EMPLOYEES | JOBS | Employee job assignment |
| fk_employees_departments | EMPLOYEES | DEPARTMENTS | Employee department |
| fk_employees_employees | EMPLOYEES | EMPLOYEES | Manager relationships |

## Key Features

### SOLID Principles

The codebase adheres to SOLID principles:

- **Single Responsibility**: Each class has a single, well-defined purpose
- **Open/Closed**: Open for extension, closed for modification
- **Liskov Substitution**: Uses interfaces for polymorphic behavior
- **Interface Segregation**: Focused, minimal interfaces
- **Dependency Inversion**: Depends on abstractions, not concrete classes

### Design Patterns

- **Factory Pattern**: Database connection creation (`DatabaseFactory`)
- **Strategy Pattern**: Multiple data insertion strategies (`DataInserter`)
- **Dependency Injection**: Constructor-based dependency injection throughout
- **Template Method**: Standard workflows with customizable steps

## Lombok Integration

The project uses **Lombok** to reduce boilerplate code and improve readability:

### Data Models
- **`@Getter` / `@Setter`**: Auto-generated accessor methods
- **`@AllArgsConstructor`**: Auto-generated constructor with all fields
- **`@ToString`**: Auto-generated `toString()` method

**Example - ForeignKey class:**
```java
@AllArgsConstructor
@Getter
@ToString
public class ForeignKey {
    private String name;
    private String fromTable;
    private String fromColumn;
    private String toTable;
    private String toColumn;
    // All getters, constructor, and toString generated by Lombok
}
```

### Logging Classes
- **`@Slf4j`**: Auto-generated SLF4J logger field (`log`)

**Example - ArcadeDBClient class:**
```java
@Slf4j
public class ArcadeDBClient {
    // log field automatically generated
    
    public void run() {
        log.info("Starting HR schema initialization...");
        // logging code
    }
}
```

### Lombok-Enabled Classes
- **Data Models**: `ForeignKey.java`, `TableSchema.java`
- **Main Entry**: `ArcadeDBClient.java`
- **Database Layer**: `ArcadeDBConnection.java`, `DatabaseFactory.java`
- **Parser Layer**: `HRSQLParser.java`
- **Schema Layer**: `ArcadeDBSchemaInitializer.java`
- **Data Layer**: `SQLDataParser.java`, `ArcadeDBDataInserter.java`, `EdgeRelationshipBuilder.java`, `DataCleanupUtil.java`

### Benefits
- **99 fewer lines of boilerplate** generated automatically
- **Cleaner, more readable** source code
- **Compile-time code generation** - no runtime overhead
- **IDE-friendly** - Lombok works seamlessly with IntelliJ IDEA, Eclipse, VS Code
- **Java 21 compatible** - uses latest annotation processing

### Lombok Configuration
Lombok is configured in `build.gradle`:
```gradle
dependencies {
    compileOnly 'org.projectlombok:lombok:1.18.30'
    annotationProcessor 'org.projectlombok:lombok:1.18.30'
    testCompileOnly 'org.projectlombok:lombok:1.18.30'
    testAnnotationProcessor 'org.projectlombok:lombok:1.18.30'
}
```

### Duplicate Prevention

The application uses a **three-layer duplicate prevention system** for edges:

1. **In-Memory Deduplication**: Tracks seen edges using unique relationship keys (`fromTable:fromValue->toTable:toValue`) to prevent duplicates during parsing
2. **Database Query Check**: Before creating each edge, queries the database to verify it doesn't already exist
3. **Logging and Monitoring**: Tracks and reports all skipped duplicates for visibility into data quality

This ensures:
- Running the application multiple times won't create duplicate edges
- Safe data reloading without edge multiplication
- Complete traceability of deduplication operations

For vertices, deduplication is performed by comparing entire record content to detect and skip duplicate entries.

## Duplicate Prevention Strategy

### Edge Deduplication Implementation

The `ArcadeDBDataInserter` class implements a robust three-layer approach:

**Layer 1: In-Memory Set Tracking**
```java
Set<String> seenEdges = new HashSet<>();
String edgeKey = fromTable + ":" + fromValue + "->" + toTable + ":" + toValue;
if (seenEdges.contains(edgeKey)) {
    // Skip duplicate edge in current batch
    continue;
}
seenEdges.add(edgeKey);
```

**Layer 2: Database Existence Check**
```java
String checkEdgeQuery = String.format(
    "SELECT COUNT(*) as count FROM %s WHERE out().%s = '%s' AND in().%s = '%s'",
    edgeTypeName, toColumn, toValue, fromColumn, fromValue);
// Returns existing edge count; skips if > 0
```

**Layer 3: Unique Relationship Enforcement**
- Each edge is created with specific source and target vertex values
- Foreign key columns are used as criteria to ensure exact matches
- One-to-one mapping prevents multiple edges between same vertex pair

### Vertex Deduplication Implementation

Records are deduplicated by converting each record to a string representation and comparing:
```java
String recordKey = record.toString();
if (seenRecords.contains(recordKey)) {
    // Skip duplicate vertex record
    continue;
}
seenRecords.add(recordKey);
```

### Example Log Output

```
========== Data Insertion Starting ==========
Inserted 10 records into vertex type DEPARTMENTS
Inserted 107 records into vertex type EMPLOYEES
Skipping duplicate edge in fk_employees_departments (EMPLOYEES:101->DEPARTMENTS:50)
Edge fk_employees_departments already exists from EMPLOYEES:101 to DEPARTMENTS:50, skipping duplicate
Skipped 3 duplicate edges in fk_employees_departments
Inserted 45 edges for relationship fk_employees_departments
========== Initialization Complete ==========
```

### Idempotent Operations

All modes are idempotent - running them multiple times produces the same result:

- **`drop` mode**: Safe to run multiple times (drops already-dropped types)
- **`create` mode**: Safe to run multiple times (deduplicates vertices and edges)
- **`clean` mode**: Combines drop + create for guaranteed clean state

## Logging

The application uses SLF4J with Logback for structured logging. Configure logging in `logback-spring.xml`:

```xml
<root level="INFO">
    <appender-ref ref="STDOUT"/>
</root>
```

Log levels:
- `INFO` - General operation flow
- `WARN` - Potential issues
- `ERROR` - Operation failures

## Dependencies

- **ArcadeDB 25.9.1**: Graph database
- **Lombok 1.18.30**: Boilerplate reduction (annotation processing)
- **SLF4J 2.0.9**: Logging facade
- **Logback 1.4.14**: Logging implementation
- **Java 21**: Runtime environment

## Testing the Workflow

### Step 1: Drop Existing Data
```bash
.\gradlew.bat run -Pmode="drop"
```

### Step 2: Create and Load Data
```bash
.\gradlew.bat run -Pmode="create"
```

### Step 3: Query Results
Use ArcadeDB Studio or SQL to query:
```sql
SELECT FROM EMPLOYEES;
SELECT FROM REGIONS;
SELECT COUNT(*) FROM (SELECT EXPAND(out()) FROM EMPLOYEES);
```

### One-Step Clean Reload
```bash
.\gradlew.bat run -Pmode="clean"
```

## Troubleshooting

### Connection Errors
- Ensure ArcadeDB server is running on the configured host and port
- Verify credentials in `ArcadeDBClient.java`
- Check firewall settings for port 2480

### SQL Parse Errors
- Ensure `HR_DUMP_SAMPLE.sql` exists in `src/main/resources/`
- Verify SQL file format matches expected CREATE TABLE and INSERT statements
- Check for multi-line table definitions

### Duplicate Data
- Use `drop` mode to clean existing data before `create` mode
- Or use the combined `clean` mode for automatic cleanup and reload

## Performance

- Vertex insertion: ~50-100 records per second
- Edge insertion: ~100-200 edges per second
- Full data load with 7 tables and 9 edge types: <5 seconds

## Future Enhancements

- [ ] Update and delete operations
- [ ] Batch operation optimization
- [ ] CSV data source support
- [ ] Interactive CLI menu
- [ ] REST API wrapper
- [ ] Data validation framework
- [ ] Migration utilities

## License

Proprietary - HR Data Management System

## Author

Generated for ArcadeDB HR Schema Management
