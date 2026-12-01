package com.shopstream.store.domain.model;

import java.math.BigDecimal;
import java.util.List;

public record Product(
        String id,
        String sku,
        String name,
        String description,
        ProductCategory category,
        BigDecimal price,
        int stock,
        ProductStatus status,
        List<String> tags) {
}
