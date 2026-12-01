package com.example.shopping.dto;

import java.math.BigDecimal;
import java.util.List;

public record ListResponse(
        List<ItemDto> items,
        BigDecimal total,
        BigDecimal spendingLimit,
        boolean overBudget
) {}