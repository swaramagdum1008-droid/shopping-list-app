package com.example.shopping.exception;

public class DuplicateItemException extends ShoppingException {
    public DuplicateItemException(String name) {
        super("\"" + name + "\" is already on your list");
    }
}