package org.example.database;

import com.arcadedb.remote.RemoteDatabase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Factory for creating and managing databases
 * Follows Factory Pattern for database creation
 */
public class DatabaseFactory {
    
    private static final Logger log = LoggerFactory.getLogger(DatabaseFactory.class);
    
    private String host;
    private int port;
    private String database;
    private String username;
    private String password;
    private DatabaseConnection connection;
    
    public DatabaseFactory(String host, int port, String database, String username, String password) {
        this.host = host;
        this.port = port;
        this.database = database;
        this.username = username;
        this.password = password;
        this.connection = new ArcadeDBConnection(host, port, database, username, password);
    }
    
    /**
     * Initialize database connection, creating database if needed
     */
    public DatabaseConnection initializeConnection() throws Exception {
        try {
            connection.connect();
            log.info("Connected to existing database: {}", database);
        } catch (Exception e) {
            log.warn("Cannot connect to database {}. Attempting to create it...", database);
            createDatabase();
            
            // Create a new connection object for the newly created database
            connection = new ArcadeDBConnection(host, port, database, username, password);
            
            // Wait for database to be initialized
            waitForDatabaseReady();
            
            connection.connect();
            log.info("Successfully created and connected to new database: {}", database);
        }
        return connection;
    }
    
    /**
     * Create a new database on the server
     */
    private void createDatabase() throws Exception {
        log.info("Creating database: {}", database);
        
        RemoteDatabase serverDb = null;
        try {
            serverDb = new RemoteDatabase(host, port, "server", username, password);
            log.debug("Connected to server database for creation");
            serverDb.command("sql", "CREATE DATABASE " + database);
            log.info("Database {} created successfully", database);
        } catch (Exception e) {
            log.error("Failed to create database: {}", database, e);
            throw e;
        } finally {
            if (serverDb != null) {
                serverDb.close();
            }
        }
    }
    
    /**
     * Wait for the newly created database to be ready for operations
     * ArcadeDB needs time to initialize the database after creation
     */
    private void waitForDatabaseReady() throws Exception {
        int maxRetries = 10;
        int retryCount = 0;
        
        while (retryCount < maxRetries) {
            try {
                // Try a simple connection test
                RemoteDatabase testDb = new RemoteDatabase(host, port, database, username, password);
                testDb.query("sql", "SELECT 1");
                testDb.close();
                log.info("Database {} is ready for operations", database);
                return;
            } catch (Exception e) {
                retryCount++;
                if (retryCount >= maxRetries) {
                    log.error("Database {} did not become ready after {} retries", database, maxRetries);
                    throw e;
                }
                log.debug("Database not ready yet (attempt {}/{}), waiting...", retryCount, maxRetries);
                Thread.sleep(500); // Wait 500ms before retrying
            }
        }
    }

    
    public DatabaseConnection getConnection() {
        if (!connection.isConnected()) {
            throw new IllegalStateException("Connection not initialized. Call initializeConnection() first.");
        }
        return connection;
    }
}
