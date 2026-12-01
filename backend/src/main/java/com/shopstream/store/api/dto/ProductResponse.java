package com.shopstream.store.api.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProductResponse(
        String id,
        String sku,
        String name,
        String description,
        String category,
        BigDecimal price,
        int stock,
        String status,
        List<String> tags) {
}
