# Oracle HR Schema Dump - Visual Guide

## What Does an HR Schema Dump Look Like?

An Oracle HR schema database dump is a SQL script file that contains all the commands needed to recreate the database from scratch. Here's a breakdown:

---

## 1. **Table Definitions Section**

Each table is defined with all its columns, data types, and constraints:

```sql
CREATE TABLE "HR"."EMPLOYEES" 
(   
    "EMPLOYEE_ID" NUMBER(6,0),
    "FIRST_NAME" VARCHAR2(20),
    "LAST_NAME" VARCHAR2(25),
    "EMAIL" VARCHAR2(25),
    "PHONE_NUMBER" VARCHAR2(20),
    "HIRE_DATE" DATE,
    "JOB_ID" VARCHAR2(10),
    "SALARY" NUMBER(8,2),
    "COMMISSION_PCT" NUMBER(2,2),
    "MANAGER_ID" NUMBER(6,0),
    "DEPARTMENT_ID" NUMBER(4,0)
);
```

**Data Types Used:**
- `NUMBER` - For integers and decimals
- `VARCHAR2` - For variable-length strings
- `DATE` - For dates
- `CHAR` - For fixed-length strings

---

## 2. **Constraints Section**

### Primary Keys (Unique row identifiers)
```sql
ALTER TABLE "HR"."EMPLOYEES" ADD CONSTRAINT "EMP_ID_PK" PRIMARY KEY ("EMPLOYEE_ID");
ALTER TABLE "HR"."JOBS" ADD CONSTRAINT "JOB_ID_PK" PRIMARY KEY ("JOB_ID");
```

### Foreign Keys (References to other tables)
```sql
ALTER TABLE "HR"."EMPLOYEES" ADD CONSTRAINT "EMP_DEPT_FK" FOREIGN KEY ("DEPARTMENT_ID")
    REFERENCES "HR"."DEPARTMENTS" ("DEPARTMENT_ID") ENABLE;

ALTER TABLE "HR"."EMPLOYEES" ADD CONSTRAINT "EMP_JOB_FK" FOREIGN KEY ("JOB_ID")
    REFERENCES "HR"."JOBS" ("JOB_ID") ENABLE;
```

### Unique Constraints
```sql
ALTER TABLE "HR"."EMPLOYEES" ADD CONSTRAINT "EMP_EMAIL_UK" UNIQUE ("EMAIL") ENABLE;
```

### Check Constraints (Data validation)
```sql
ALTER TABLE "HR"."EMPLOYEES" ADD CONSTRAINT "EMP_SALARY_MIN" CHECK (salary > 0) ENABLE;
ALTER TABLE "HR"."JOBS" ADD CONSTRAINT "JOB_MIN_SALARY_CHK" CHECK (min_salary >= 0) ENABLE;
```

---

## 3. **Sequences Section**

Auto-incrementing sequences for generating IDs:

```sql
CREATE SEQUENCE "HR"."EMPLOYEES_SEQ"
MINVALUE 1 MAXVALUE 9999
INCREMENT BY 1
START WITH 208
CACHE 20 NOORDER NOCYCLE;

CREATE SEQUENCE "HR"."DEPARTMENTS_SEQ"
MINVALUE 1 MAXVALUE 9999
INCREMENT BY 10
START WITH 280
CACHE 20 NOORDER NOCYCLE;
```

---

## 4. **Indexes Section**

For faster data retrieval:

```sql
CREATE INDEX "HR"."EMP_DEPARTMENT_IX" ON "HR"."EMPLOYEES" ("DEPARTMENT_ID");
CREATE INDEX "HR"."EMP_JOB_IX" ON "HR"."EMPLOYEES" ("JOB_ID");
CREATE INDEX "HR"."EMP_MANAGER_IX" ON "HR"."EMPLOYEES" ("MANAGER_ID");
CREATE INDEX "HR"."EMP_NAME_IX" ON "HR"."EMPLOYEES" ("LAST_NAME", "FIRST_NAME");
CREATE INDEX "HR"."DEPT_LOC_IX" ON "HR"."DEPARTMENTS" ("LOCATION_ID");
```

---

## 5. **Data Section (INSERT Statements)**

Sample records from each table:

### REGIONS Table
```sql
INSERT INTO HR.REGIONS (REGION_ID, REGION_NAME) VALUES (1, 'Europe');
INSERT INTO HR.REGIONS (REGION_ID, REGION_NAME) VALUES (2, 'Americas');
INSERT INTO HR.REGIONS (REGION_ID, REGION_NAME) VALUES (3, 'Asia');
INSERT INTO HR.REGIONS (REGION_ID, REGION_NAME) VALUES (4, 'Middle East and Africa');
```

### COUNTRIES Table
```sql
INSERT INTO HR.COUNTRIES (COUNTRY_ID, COUNTRY_NAME, REGION_ID) 
VALUES ('US', 'United States of America', 2);
INSERT INTO HR.COUNTRIES (COUNTRY_ID, COUNTRY_NAME, REGION_ID) 
VALUES ('UK', 'United Kingdom', 1);
```

### EMPLOYEES Table
```sql
INSERT INTO HR.EMPLOYEES (EMPLOYEE_ID, FIRST_NAME, LAST_NAME, EMAIL, PHONE_NUMBER, HIRE_DATE, JOB_ID, SALARY, COMMISSION_PCT, MANAGER_ID, DEPARTMENT_ID) 
VALUES (100, 'Steven', 'King', 'SKING', '515.1234567', TO_DATE('17-JUN-1987','DD-MON-YYYY'), 'AD_PRES', 24000, NULL, NULL, 90);

INSERT INTO HR.EMPLOYEES (EMPLOYEE_ID, FIRST_NAME, LAST_NAME, EMAIL, PHONE_NUMBER, HIRE_DATE, JOB_ID, SALARY, COMMISSION_PCT, MANAGER_ID, DEPARTMENT_ID) 
VALUES (101, 'Neena', 'Kochhar', 'NKOCHHAR', '515.1234568', TO_DATE('21-SEP-1989','DD-MON-YYYY'), 'AD_VP', 17000, NULL, 100, 90);
```

### JOB_HISTORY Table
```sql
INSERT INTO HR.JOB_HISTORY (EMPLOYEE_ID, START_DATE, END_DATE, JOB_ID, DEPARTMENT_ID) 
VALUES (100, TO_DATE('17-JUN-1987','DD-MON-YYYY'), TO_DATE('17-JUN-1993','DD-MON-YYYY'), 'AD_ASST', 90);
```

---

## 6. **Final Commit**

```sql
COMMIT;
```

---

## HR Schema Table Relationships

```
REGIONS
    ↓
COUNTRIES
    ↓
LOCATIONS
    ↓
DEPARTMENTS ← (has manager) ← EMPLOYEES
    ↑                             ↑
    └─── JOBS ←─────────────────┘
                                  ↑
                             JOB_HISTORY
```

---

## File Size and Line Count Reference

| Component | Typical Count |
|-----------|--------------|
| Table Definitions | ~20 lines |
| Constraints | ~40 lines |
| Sequences | ~10 lines |
| Indexes | ~15 lines |
| Region Data | ~10 rows |
| Countries Data | ~25 rows |
| Locations Data | ~25 rows |
| Jobs Data | ~20 rows |
| Departments Data | ~15 rows |
| Employees Data | ~107 rows (full HR schema) |
| Job History Data | ~10-50 rows |
| **Total Lines** | **~2,000-3,000 lines** |

---

## Export Formats Available

### 1. **SQL Text Format** (from our scripts)
- Human readable
- Easy to version control
- Can be edited manually
- Requires execution to restore

### 2. **CSV Format** (from Java application)
```
EMPLOYEE_ID,FIRST_NAME,LAST_NAME,EMAIL,SALARY,HIRE_DATE
100,Steven,King,SKING,24000,17-JUN-1987
101,Neena,Kochhar,NKOCHHAR,17000,21-SEP-1989
```

### 3. **JSON Format** (from Java application)
```json
[
  {
    "EMPLOYEE_ID": 100,
    "FIRST_NAME": "Steven",
    "LAST_NAME": "King",
    "EMAIL": "SKING",
    "SALARY": 24000,
    "HIRE_DATE": "17-JUN-1987"
  },
  {
    "EMPLOYEE_ID": 101,
    "FIRST_NAME": "Neena",
    "LAST_NAME": "Kochhar",
    "EMAIL": "NKOCHHAR",
    "SALARY": 17000,
    "HIRE_DATE": "21-SEP-1989"
  }
]
```

### 4. **Oracle Data Pump Format** (Binary)
- File extension: `.dmp`
- Compressed and optimized
- Fastest import/export
- Not human readable

---

## Complete Dump File Structure

```
HR_DUMP.sql
├── Header Comments
│   ├── Export Date
│   ├── Database Name
│   └── Schema Owner
├── TABLE DEFINITIONS
│   ├── REGIONS
│   ├── COUNTRIES
│   ├── LOCATIONS
│   ├── DEPARTMENTS
│   ├── JOBS
│   ├── EMPLOYEES
│   └── JOB_HISTORY
├── PRIMARY KEYS
├── FOREIGN KEYS
├── UNIQUE CONSTRAINTS
├── CHECK CONSTRAINTS
├── SEQUENCES
├── INDEXES
├── DATA (INSERT Statements)
│   ├── REGIONS data
│   ├── COUNTRIES data
│   ├── LOCATIONS data
│   ├── JOBS data
│   ├── DEPARTMENTS data
│   ├── EMPLOYEES data
│   └── JOB_HISTORY data
└── COMMIT;
```

---

## Key Points

✓ **Complete**: Contains schema + data + constraints + indexes
✓ **Portable**: Can be run on any Oracle database
✓ **Recoverable**: Full restore from single file
✓ **Auditable**: SQL commands are visible
✓ **Versionable**: Can be stored in Git
✓ **Reproducible**: Same output every time

---

## Using the Sample File

To see what a real HR dump looks like:

1. View the file: `HR_DUMP_SAMPLE.sql`
2. This contains all table structures, constraints, and sample data
3. Typical full HR schema dump is 2000-5000 lines depending on data volume

---

## Time to Export by Method

| Method | Time (Small DB) | Time (Large DB) |
|--------|-----------------|-----------------|
| SQL*Plus Text | 1-5 seconds | 5-30 seconds |
| Data Pump | 0.5-2 seconds | 1-10 seconds |
| Java Application | 2-5 seconds | 10-60 seconds |

---

## Restore Process

```bash
# From SQL dump
sqlplus hr/hr @HR_DUMP.sql

# From Data Pump
impdp hr/hr directory=data_pump_dir dumpfile=hr_dump.dmp

# Verify
sqlplus hr/hr -c "SELECT COUNT(*) FROM employees;"
```
