package com.example.shopping.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public record ReorderRequest(
        @NotNull(message = "Item IDs are required")
        List<Long> ids
) {}