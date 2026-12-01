package com.example.shopping.exception;

public class UserNotFoundException extends ShoppingException {
    public UserNotFoundException(String username) {
        super("User not found: " + username);
    }
}