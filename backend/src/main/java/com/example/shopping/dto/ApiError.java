package com.example.shopping.dto;

/** The JSON body of every error response, for example {"error":"Item 5 was not found"}. */
public record ApiError(String error) {
}