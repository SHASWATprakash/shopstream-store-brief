package com.shopstream.store.api.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProductResponse(
        String id,
        String sku,
        String name,
        String shortDescription,
        String description,
        String category,
        BigDecimal price,
        int stockLevel,
        String status,
        List<String> tags) {
}
