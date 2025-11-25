package org.example.database;

import com.arcadedb.remote.RemoteDatabase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * ArcadeDB-specific implementation of DatabaseConnection
 * Follows Single Responsibility Principle - only handles connection
 */
public class ArcadeDBConnection implements DatabaseConnection {
    
    private static final Logger log = LoggerFactory.getLogger(ArcadeDBConnection.class);
    
    private String host;
    private int port;
    private String database;
    private String username;
    private String password;
    
    private RemoteDatabase db;
    
    public ArcadeDBConnection(String host, int port, String database, String username, String password) {
        this.host = host;
        this.port = port;
        this.database = database;
        this.username = username;
        this.password = password;
    }
    
    @Override
    public void connect() throws Exception {
        try {
            log.info("Connecting to ArcadeDB at {}:{} with database: {}", host, port, database);
            db = new RemoteDatabase(host, port, database, username, password);
            
            // Ensure database is open/available by running a simple query
            try {
                db.query("sql", "SELECT 1");
                log.info("Successfully connected and verified database: {}", database);
            } catch (Exception verifyError) {
                log.warn("Database connection created but verification failed: {}", verifyError.getMessage());
                // Close and re-throw to allow retry/recovery
                if (db != null) {
                    db.close();
                    db = null;
                }
                throw verifyError;
            }
        } catch (Exception e) {
            log.error("Failed to connect to database: {}", database);
            throw e;
        }
    }
    
    @Override
    public RemoteDatabase getDatabase() {
        if (db == null) {
            throw new IllegalStateException("Database connection not established. Call connect() first.");
        }
        return db;
    }
    
    @Override
    public void close() {
        if (db != null) {
            db.close();
            log.info("Database connection closed");
        }
    }
    
    @Override
    public boolean isConnected() {
        return db != null;
    }
}
