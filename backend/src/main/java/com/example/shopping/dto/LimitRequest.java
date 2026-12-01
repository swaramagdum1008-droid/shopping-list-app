package com.example.shopping.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import java.math.BigDecimal;

/** limit == null removes the limit. */
public record LimitRequest(
        @DecimalMin(value = "0.00", message = "Limit cannot be negative.")
        @Digits(integer = 7, fraction = 2, message = "Limit can have at most 2 decimal places.")
        BigDecimal limit
) {}