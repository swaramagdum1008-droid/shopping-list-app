package com.example.shopping.exception;

public class InvalidOrderException extends ShoppingException {
    public InvalidOrderException() {
        super("The new order must contain every item exactly once");
    }
}