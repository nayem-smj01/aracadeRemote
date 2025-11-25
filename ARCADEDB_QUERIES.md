# ArcadeDB Graph Queries for OpenBeer Dataset

This document contains ArcadeDB SQL queries for analyzing and visualizing the OpenBeer dataset imported from https://github.com/ArcadeData/arcadedb-datasets/raw/main/orientdb/OpenBeer.gz

## Dataset Overview
The OpenBeer dataset contains:
- **Beers**: Beer information with name, style, ABV (alcohol by volume), IBU (International Bitterness Units)
- **Breweries**: Brewery information with name, city, state
- **Relationships**: Beers produced by breweries, styles categorization

---

## 1. EXPLORE DATASET STRUCTURE

### 1.1 List all vertex types
```sql
SELECT FROM schema:types WHERE superClass = 'V'
```

### 1.2 List all edge types
```sql
SELECT FROM schema:types WHERE superClass = 'E'
```

### 1.3 Count documents in each type
```sql
SELECT name, count(*) as count FROM (
  SELECT name FROM schema:types
) LET count = (SELECT COUNT(*) FROM $current.name)
GROUP BY name
ORDER BY count DESC
```

---

## 2. BREWERY ANALYSIS

### 2.1 Get all breweries with beer count
```sql
SELECT 
  name,
  city,
  state,
  COUNT(out('produces')) as beerCount
FROM Brewery
GROUP BY name, city, state
ORDER BY beerCount DESC
LIMIT 20
```

### 2.2 Top breweries by number of beers
```sql
SELECT 
  @rid,
  name,
  city,
  state,
  COUNT(out('produces')) as totalBeers
FROM Brewery
LET beerCount = (SELECT COUNT(*) FROM (TRAVERSE out('produces') FROM $current))
GROUP BY name
ORDER BY totalBeers DESC
LIMIT 10
```

### 2.3 Breweries in specific state (e.g., Colorado)
```sql
SELECT 
  name,
  city,
  state
FROM Brewery
WHERE state = 'CO'
ORDER BY name
LIMIT 20
```

---

## 3. BEER ANALYSIS

### 3.1 Top beers by ABV (Alcohol by Volume)
```sql
SELECT 
  name,
  style,
  abv,
  ibu,
  out('producedBy')[0].name as brewery
FROM Beer
WHERE abv IS NOT NULL
ORDER BY abv DESC
LIMIT 20
```

### 3.2 Top beers by IBU (International Bitterness Units)
```sql
SELECT 
  name,
  style,
  ibu,
  abv,
  out('producedBy')[0].name as brewery
FROM Beer
WHERE ibu IS NOT NULL
ORDER BY ibu DESC
LIMIT 20
```

### 3.3 Beers by style with statistics
```sql
SELECT 
  style,
  COUNT(*) as count,
  AVG(abv) as avgAbv,
  AVG(ibu) as avgIbu,
  MAX(abv) as maxAbv,
  MAX(ibu) as maxIbu
FROM Beer
WHERE style IS NOT NULL
GROUP BY style
ORDER BY count DESC
LIMIT 20
```

### 3.4 Find beers by specific brewery
```sql
SELECT 
  name,
  style,
  abv,
  ibu
FROM Beer
WHERE in('produces')[0].name = 'Your Brewery Name'
ORDER BY name
```

---

## 4. RELATIONSHIP GRAPH QUERIES

### 4.1 Brewery to Beer relationships with details
```sql
SELECT 
  EXPAND(out('produces'))
FROM Brewery
WHERE name = 'Sierra Nevada'
LET beers = (SELECT name, style, abv, ibu FROM EXPAND(out('produces')))
```

### 4.2 Beer with brewery information
```sql
SELECT 
  name as beerName,
  style,
  abv,
  ibu,
  in('produces')[0].name as breweryName,
  in('produces')[0].city as city,
  in('produces')[0].state as state
FROM Beer
LIMIT 20
```

### 4.3 Find similar beers (same style)
```sql
SELECT 
  b.name as beer1,
  b.style,
  EXPAND(in('hasStyle'))
FROM Beer b
WHERE b.name = 'IPA Beer Name'
LIMIT 10
```

---

## 5. GRAPH TRAVERSAL QUERIES

### 5.1 Find all beers for a specific brewery using TRAVERSE
```sql
TRAVERSE out('produces') FROM (SELECT FROM Brewery WHERE name = 'Your Brewery')
```

### 5.2 Find breweries and their top beers
```sql
SELECT 
  @rid,
  name,
  COUNT(out('produces')) as totalBeers
FROM Brewery
WHERE COUNT(out('produces')) > 5
ORDER BY totalBeers DESC
LIMIT 10
```

### 5.3 Multi-hop traversal - Beer → Brewery → State
```sql
SELECT 
  name as beerName,
  style,
  out('producedBy')[0].name as breweryName,
  out('producedBy')[0].state as state
FROM Beer
WHERE out('producedBy').size() > 0
LIMIT 20
```

---

## 6. GRAPH STATISTICS & ANALYTICS

### 6.1 Distribution of beers by style (histogram)
```sql
SELECT 
  style,
  COUNT(*) as frequency
FROM Beer
WHERE style IS NOT NULL
GROUP BY style
ORDER BY frequency DESC
```

### 6.2 ABV distribution analysis
```sql
SELECT 
  CASE
    WHEN abv < 3 THEN 'Light'
    WHEN abv < 6 THEN 'Medium'
    WHEN abv < 8 THEN 'Strong'
    ELSE 'Very Strong'
  END as abvCategory,
  COUNT(*) as count
FROM Beer
WHERE abv IS NOT NULL
GROUP BY abvCategory
ORDER BY count DESC
```

### 6.3 IBU distribution analysis
```sql
SELECT 
  CASE
    WHEN ibu < 25 THEN 'Mild'
    WHEN ibu < 40 THEN 'Moderate'
    WHEN ibu < 60 THEN 'Bitter'
    ELSE 'Very Bitter'
  END as ibuCategory,
  COUNT(*) as count
FROM Beer
WHERE ibu IS NOT NULL
GROUP BY ibuCategory
ORDER BY count DESC
```

### 6.4 Overall database statistics
```sql
SELECT 
  'Breweries' as type, COUNT(*) as count FROM Brewery
UNION
SELECT 'Beers' as type, COUNT(*) as count FROM Beer
UNION
SELECT 'Styles' as type, COUNT(*) as count FROM (SELECT DISTINCT style FROM Beer WHERE style IS NOT NULL)
```

---

## 7. ADVANCED GRAPH QUERIES

### 7.1 Find breweries with highest average ABV
```sql
SELECT 
  in('produces')[0].name as breweryName,
  AVG(abv) as avgAbv,
  COUNT(*) as beerCount
FROM Beer
WHERE abv IS NOT NULL AND in('produces').size() > 0
GROUP BY in('produces')[0].name
ORDER BY avgAbv DESC
LIMIT 10
```

### 7.2 Beer recommendations - Similar to a specific beer
```sql
SELECT 
  name,
  style,
  abv,
  ibu
FROM Beer
WHERE style = (SELECT style FROM Beer WHERE name = 'Target Beer Name')
  AND name != 'Target Beer Name'
LIMIT 10
```

### 7.3 Breweries in the same state with their beer styles
```sql
SELECT 
  name,
  state,
  COUNT(out('produces')) as beerCount
FROM Brewery
WHERE state = 'CA'
ORDER BY beerCount DESC
```

### 7.4 Find beer styles produced by multiple breweries
```sql
SELECT 
  style,
  COUNT(DISTINCT in('produces')[0].@rid) as breweryCount,
  COUNT(*) as beerCount
FROM Beer
WHERE style IS NOT NULL
GROUP BY style
HAVING breweryCount > 5
ORDER BY breweryCount DESC
```

---

## 8. GRAPH VISUALIZATION QUERIES

### 8.1 Get graph data for visualization (Brewery-Beer network)
```sql
SELECT 
  @rid as id,
  name,
  'Brewery' as type
FROM Brewery
UNION
SELECT 
  @rid as id,
  name,
  'Beer' as type
FROM Beer
```

### 8.2 Get edges for network graph
```sql
SELECT 
  @rid,
  out as source,
  in as target,
  'produces' as relationship
FROM produces
```

### 8.3 Subgraph: Top 5 breweries and their beers
```sql
SELECT EXPAND(
  UNION(
    SELECT * FROM Brewery WHERE COUNT(out('produces')) >= (
      SELECT PERCENTILE(COUNT(out('produces')), 0.95) 
      FROM Brewery 
      GROUP BY @rid
    ),
    TRAVERSE out('produces') FROM (
      SELECT * FROM Brewery WHERE COUNT(out('produces')) >= (
        SELECT PERCENTILE(COUNT(out('produces')), 0.95) 
        FROM Brewery 
        GROUP BY @rid
      )
    )
  )
)
```

### 8.4 Ego network (1-hop from a brewery)
```sql
SELECT EXPAND(
  UNION(
    SELECT * FROM Brewery WHERE name = 'Sierra Nevada',
    TRAVERSE out('produces', 1) FROM (SELECT FROM Brewery WHERE name = 'Sierra Nevada')
  )
)
```

---

## 9. USEFUL AGGREGATION QUERIES

### 9.1 Beer style popularity across breweries
```sql
SELECT 
  style,
  COUNT(DISTINCT in('produces')[0].@rid) as breweryCount,
  COUNT(*) as beerCount,
  AVG(abv) as avgAbv,
  AVG(ibu) as avgIbu
FROM Beer
WHERE style IS NOT NULL
GROUP BY style
ORDER BY beerCount DESC
LIMIT 15
```

### 9.2 Regional beer statistics
```sql
SELECT 
  in('produces')[0].state as state,
  COUNT(*) as beerCount,
  AVG(abv) as avgAbv,
  AVG(ibu) as avgIbu,
  COUNT(DISTINCT in('produces')[0].@rid) as breweryCount
FROM Beer
WHERE in('produces').size() > 0
GROUP BY in('produces')[0].state
ORDER BY beerCount DESC
```

### 9.3 Top beer styles by ABV
```sql
SELECT 
  style,
  COUNT(*) as count,
  AVG(abv) as avgAbv,
  MAX(abv) as maxAbv,
  MIN(abv) as minAbv
FROM Beer
WHERE style IS NOT NULL AND abv IS NOT NULL
GROUP BY style
ORDER BY avgAbv DESC
LIMIT 15
```

---

## 10. IMPORT & SETUP NOTES

### To import OpenBeer dataset:
1. Download: `wget https://github.com/ArcadeData/arcadedb-datasets/raw/main/orientdb/OpenBeer.gz`
2. Extract: `gunzip OpenBeer.gz`
3. Import in ArcadeDB Studio or use the import command

### To run these queries in ArcadeDB Studio:
1. Open the Query Editor
2. Select the database (food/OpenBeer)
3. Copy and paste a query
4. Execute (Ctrl+Enter or click Execute button)

### For visualizations:
- Use ArcadeDB Studio's graph visualization feature
- Export results as JSON/CSV for external visualization tools
- Use D3.js, Cytoscape.js, or similar for custom visualizations

---

## Notes
- Replace `'Your Brewery Name'` and `'Target Beer Name'` with actual values from the database
- The dataset may use different property names - adjust queries accordingly
- Performance may vary based on dataset size - consider using LIMIT for large queries
- Use EXPLAIN to check query execution plans
