package com.roombooking.exception;

/**
 * Custom runtime exception for database and data access errors.
 * This is a best practice to wrap generic SQLExceptions.
 */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
