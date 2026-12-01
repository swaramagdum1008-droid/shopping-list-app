package com.example.shopping.dto;

import java.math.BigDecimal;

public record ItemDto(
        Long id,
        String name,
        BigDecimal price,
        int quantity,
        boolean purchased,
        int position
) {}