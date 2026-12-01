package com.example.shopping.dto;

import jakarta.validation.constraints.NotNull;

public record PurchasedRequest(
        @NotNull Boolean purchased
) {}