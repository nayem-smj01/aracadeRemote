package org.example.exception;

/**
 * Custom runtime exception for SQL file loading errors
 * Follows fail-fast principle for better error handling
 */
public class SQLFileLoadException extends RuntimeException {
    
    public SQLFileLoadException(String message) {
        super(message);
    }
    
    public SQLFileLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
