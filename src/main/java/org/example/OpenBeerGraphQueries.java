package org.example;

import com.arcadedb.remote.RemoteDatabase;
import com.arcadedb.query.sql.executor.ResultSet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * OpenBeer Dataset Graph Query Examples
 * Execute various ArcadeDB queries for analyzing the OpenBeer dataset
 */
public class OpenBeerGraphQueries {
    
    private static final Logger log = LoggerFactory.getLogger(OpenBeerGraphQueries.class);
    private RemoteDatabase db;
    
    public OpenBeerGraphQueries(RemoteDatabase db) {
        this.db = db;
    }
    
    /**
     * Execute a query and log the results
     */
    private void executeAndLog(String title, String query) {
        try {
            log.info("\n========== {} ==========", title);
            log.info("Query: {}", query);
            
            ResultSet result = db.query("sql", query);
            int count = 0;
            while (result.hasNext()) {
                log.info("Result: {}", result.next().toJSON());
                count++;
                if (count >= 10) {
                    log.info("... (truncated after 10 results)");
                    break;
                }
            }
            result.close();
            log.info("Query executed successfully - {} results", count);
            
        } catch (Exception e) {
            log.error("Error executing query '{}': {} - {}", title, e.getClass().getName(), e.getMessage(), e);
        }
    }
    
    // ==================== EXPLORATION QUERIES ====================
    
    public void exploreDatasetStructure() {
        log.info("\n\n===== EXPLORING DATASET STRUCTURE =====\n");
        
        executeAndLog("Vertex Types", 
            "SELECT FROM schema:types WHERE superClass = 'V'");
        
        executeAndLog("Edge Types", 
            "SELECT FROM schema:types WHERE superClass = 'E'");
    }
    
    // ==================== BREWERY QUERIES ====================
    
    public void getBreweriesWithBeerCount() {
        executeAndLog("Breweries with Beer Count",
            "SELECT name, city, state, COUNT(out('produces')) as beerCount " +
            "FROM Brewery " +
            "GROUP BY name, city, state " +
            "ORDER BY beerCount DESC " +
            "LIMIT 20");
    }
    
    public void getTopBreweriesByBeerCount() {
        executeAndLog("Top 10 Breweries by Beer Count",
            "SELECT name, city, state, COUNT(out('produces')) as totalBeers " +
            "FROM Brewery " +
            "GROUP BY name " +
            "ORDER BY totalBeers DESC " +
            "LIMIT 10");
    }
    
    public void getBreweriesByState(String state) {
        String query = String.format(
            "SELECT name, city, state FROM Brewery WHERE state = '%s' ORDER BY name LIMIT 20",
            state);
        executeAndLog("Breweries in " + state, query);
    }
    
    // ==================== BEER QUERIES ====================
    
    public void getTopBeersByABV() {
        executeAndLog("Top 20 Beers by ABV",
            "SELECT name, style, abv, ibu, out('producedBy')[0].name as brewery " +
            "FROM Beer " +
            "WHERE abv IS NOT NULL " +
            "ORDER BY abv DESC " +
            "LIMIT 20");
    }
    
    public void getTopBeersByIBU() {
        executeAndLog("Top 20 Beers by IBU",
            "SELECT name, style, ibu, abv, out('producedBy')[0].name as brewery " +
            "FROM Beer " +
            "WHERE ibu IS NOT NULL " +
            "ORDER BY ibu DESC " +
            "LIMIT 20");
    }
    
    public void getBeersByStyle() {
        executeAndLog("Beer Statistics by Style",
            "SELECT style, COUNT(*) as count, AVG(abv) as avgAbv, AVG(ibu) as avgIbu, " +
            "MAX(abv) as maxAbv, MAX(ibu) as maxIbu " +
            "FROM Beer " +
            "WHERE style IS NOT NULL " +
            "GROUP BY style " +
            "ORDER BY count DESC " +
            "LIMIT 20");
    }
    
    public void getBeersByBrewery(String breweryName) {
        String query = String.format(
            "SELECT name, style, abv, ibu " +
            "FROM Beer " +
            "WHERE in('produces')[0].name = '%s' " +
            "ORDER BY name",
            breweryName);
        executeAndLog("Beers from " + breweryName, query);
    }
    
    // ==================== RELATIONSHIP QUERIES ====================
    
    public void getBeerWithBreweryInfo() {
        executeAndLog("Beers with Brewery Information",
            "SELECT name as beerName, style, abv, ibu, " +
            "in('produces')[0].name as breweryName, " +
            "in('produces')[0].city as city, " +
            "in('produces')[0].state as state " +
            "FROM Beer " +
            "LIMIT 20");
    }
    
    public void getBreweryBeers(String breweryName) {
        String query = String.format(
            "TRAVERSE out('produces') FROM (SELECT FROM Brewery WHERE name = '%s')",
            breweryName);
        executeAndLog("All Beers from Brewery", query);
    }
    
    // ==================== STATISTICS QUERIES ====================
    
    public void getABVDistribution() {
        executeAndLog("Beers with High ABV (>= 8%)",
            "SELECT name, style, abv FROM Beer WHERE abv IS NOT NULL AND abv >= 8 ORDER BY abv DESC LIMIT 20");
        
        executeAndLog("Beers with Medium ABV (6-8%)",
            "SELECT name, style, abv FROM Beer WHERE abv IS NOT NULL AND abv >= 6 AND abv < 8 ORDER BY abv DESC LIMIT 20");
    }
    
    public void getIBUDistribution() {
        executeAndLog("Beers with High IBU (>= 60)",
            "SELECT name, style, ibu FROM Beer WHERE ibu IS NOT NULL AND ibu >= 60 ORDER BY ibu DESC LIMIT 20");
        
        executeAndLog("Beers with Medium IBU (40-60)",
            "SELECT name, style, ibu FROM Beer WHERE ibu IS NOT NULL AND ibu >= 40 AND ibu < 60 ORDER BY ibu DESC LIMIT 20");
    }
    
    public void getDatabaseStatistics() {
        executeAndLog("Breweries Count",
            "SELECT COUNT(*) as breweryCount FROM Brewery");
        
        executeAndLog("Beers Count",
            "SELECT COUNT(*) as beerCount FROM Beer");
    }
    
    // ==================== ADVANCED QUERIES ====================
    
    public void getBreweriesWithHighestAvgABV() {
        executeAndLog("Breweries with Highest Average ABV",
            "SELECT in('produces')[0].name as breweryName, AVG(abv) as avgAbv, COUNT(*) as beerCount " +
            "FROM Beer " +
            "WHERE abv IS NOT NULL AND in('produces').size() > 0 " +
            "GROUP BY in('produces')[0].name " +
            "ORDER BY avgAbv DESC " +
            "LIMIT 10");
    }
    
    public void getRegionalBeerStatistics() {
        executeAndLog("Regional Beer Statistics",
            "SELECT in('produces')[0].state as state, COUNT(*) as beerCount, " +
            "AVG(abv) as avgAbv, AVG(ibu) as avgIbu " +
            "FROM Beer " +
            "WHERE in('produces').size() > 0 " +
            "GROUP BY in('produces')[0].state " +
            "ORDER BY beerCount DESC");
    }
    
    public void getBeerStylesPopularity() {
        executeAndLog("Beer Style Popularity",
            "SELECT style, COUNT(*) as beerCount, AVG(abv) as avgAbv, AVG(ibu) as avgIbu " +
            "FROM Beer " +
            "WHERE style IS NOT NULL " +
            "GROUP BY style " +
            "ORDER BY beerCount DESC " +
            "LIMIT 15");
    }
    
    public void getTopBeerStylesByABV() {
        executeAndLog("Top Beer Styles by ABV",
            "SELECT style, COUNT(*) as count, AVG(abv) as avgAbv, " +
            "MAX(abv) as maxAbv, MIN(abv) as minAbv " +
            "FROM Beer " +
            "WHERE style IS NOT NULL AND abv IS NOT NULL " +
            "GROUP BY style " +
            "ORDER BY avgAbv DESC " +
            "LIMIT 15");
    }
    
    // ==================== SIMILARITY & RECOMMENDATIONS ====================
    
    public void getSimilarBeers(String beerStyle) {
        String query = String.format(
            "SELECT name, style, abv, ibu " +
            "FROM Beer " +
            "WHERE style = '%s' " +
            "ORDER BY name " +
            "LIMIT 20",
            beerStyle);
        executeAndLog("Similar Beers (" + beerStyle + ")", query);
    }
    
    // ==================== GRAPH VISUALIZATION QUERIES ====================
    
    public void getGraphNodeData() {
        executeAndLog("Graph Nodes (Breweries and Beers)",
            "SELECT @rid as id, name, 'Brewery' as type FROM Brewery " +
            "UNION " +
            "SELECT @rid as id, name, 'Beer' as type FROM Beer");
    }
    
    public void getGraphEdgeData() {
        executeAndLog("Graph Edges (Produces relationships)",
            "SELECT @rid, out as source, in as target, 'produces' as relationship FROM produces");
    }
    
    public void getEgoNetwork(String breweryName) {
        String query = String.format(
            "SELECT EXPAND(" +
            "  UNION(" +
            "    SELECT * FROM Brewery WHERE name = '%s', " +
            "    TRAVERSE out('produces', 1) FROM (SELECT FROM Brewery WHERE name = '%s')" +
            "  )" +
            ")",
            breweryName, breweryName);
        executeAndLog("Ego Network - " + breweryName, query);
    }
    
    // ==================== DEMO METHOD ====================
    
    public void runAllQueries() {
        log.info("\n\n" + "=".repeat(80));
        log.info("OPENBEER DATASET - COMPREHENSIVE GRAPH ANALYSIS");
        log.info("=".repeat(80));
        
        // Exploration
        exploreDatasetStructure();
        
        // Brewery Analysis
        log.info("\n\n===== BREWERY ANALYSIS =====\n");
        getTopBreweriesByBeerCount();
        getBreweriesByState("CO");
        
        // Beer Analysis
        log.info("\n\n===== BEER ANALYSIS =====\n");
        getTopBeersByABV();
        getTopBeersByIBU();
        getBeersByStyle();
        
        // Statistics
        log.info("\n\n===== STATISTICS =====\n");
        getABVDistribution();
        getIBUDistribution();
        getDatabaseStatistics();
        
        // Advanced
        log.info("\n\n===== ADVANCED ANALYSIS =====\n");
        getBreweriesWithHighestAvgABV();
        getRegionalBeerStatistics();
        getBeerStylesPopularity();
        getTopBeerStylesByABV();
    }
}
