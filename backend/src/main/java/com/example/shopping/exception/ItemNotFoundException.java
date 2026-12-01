package com.example.shopping.exception;

public class ItemNotFoundException extends ShoppingException {
    public ItemNotFoundException(Long id) {
        super("Item " + id + " was not found");
    }
}