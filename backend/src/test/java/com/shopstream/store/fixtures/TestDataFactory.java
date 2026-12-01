package com.shopstream.store.fixtures;

import com.shopstream.store.domain.model.Product;
import com.shopstream.store.domain.model.ProductCategory;
import com.shopstream.store.domain.model.ProductStatus;

import java.math.BigDecimal;
import java.util.List;

public final class TestDataFactory {
    private TestDataFactory() {
    }

    public static Product product(String id, int stock) {
        return product(
                id,
                "SKU-" + id,
                "Test product",
                ProductCategory.ELECTRONICS,
                new BigDecimal("19.99"),
                stock,
                List.of("test"));
    }

    public static Product product(
            String id,
            String sku,
            String name,
            ProductCategory category,
            BigDecimal price,
            int stockLevel,
            List<String> tags) {
        return new Product(
                id,
                sku,
                name,
                "A reusable short product description",
                "A reusable product fixture",
                category,
                price,
                stockLevel,
                tags,
                ProductStatus.ACTIVE);
    }
}
