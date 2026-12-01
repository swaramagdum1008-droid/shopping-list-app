package com.example.shopping.exception;

/**
 * Base type for every expected, recoverable error in the shopping list.
 * ApiExceptionHandler turns these into clear error responses.
 */
public abstract class ShoppingException extends RuntimeException {

    protected ShoppingException(String message) {
        super(message);
    }

    protected ShoppingException(String message, Throwable cause) {
        super(message, cause);
    }
}