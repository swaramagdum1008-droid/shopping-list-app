package com.example.shopping.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record AddItemRequest(
        @NotBlank(message = "Item name is required.")
        @Size(max = 100, message = "Item name must be 100 characters or fewer.")
        String name,

        @DecimalMin(value = "0.00", message = "Price cannot be negative.")
        @Digits(integer = 7, fraction = 2, message = "Price can have at most 2 decimal places.")
        BigDecimal price,

        @Min(value = 1, message = "Quantity must be at least 1.")
        @Max(value = 999, message = "Quantity cannot be more than 999.")
        Integer quantity
) {}