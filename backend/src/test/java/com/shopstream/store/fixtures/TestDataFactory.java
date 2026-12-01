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
        return new Product(
                id,
                "SKU-" + id,
                "Test product",
                "A reusable product fixture",
                ProductCategory.OTHER,
                new BigDecimal("19.99"),
                stock,
                ProductStatus.ACTIVE,
                List.of("test"));
    }
}
