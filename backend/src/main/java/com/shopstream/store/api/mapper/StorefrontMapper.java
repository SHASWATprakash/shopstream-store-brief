package com.shopstream.store.api.mapper;

import com.shopstream.store.api.dto.ProductResponse;
import com.shopstream.store.domain.model.Product;
import org.springframework.stereotype.Component;

@Component
public class StorefrontMapper {
    public ProductResponse toProductResponse(Product product) {
        return new ProductResponse(
                product.id(),
                product.sku(),
                product.name(),
                product.shortDescription(),
                product.description(),
                product.category().name(),
                product.price(),
                product.stockLevel(),
                product.status().name(),
                product.tags());
    }
}
