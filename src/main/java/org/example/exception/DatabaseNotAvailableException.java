package org.example.exception;

/**
 * Custom runtime exception for database availability errors
 * Thrown when database connection is established but database is not available for operations
 */
public class DatabaseNotAvailableException extends RuntimeException {
    
    public DatabaseNotAvailableException(String message) {
        super(message);
    }
    
    public DatabaseNotAvailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
