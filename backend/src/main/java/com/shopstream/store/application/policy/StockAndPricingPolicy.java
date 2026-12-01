package com.shopstream.store.application.policy;

import com.shopstream.store.domain.exception.InsufficientStockException;
import com.shopstream.store.domain.exception.InvalidRequestException;
import com.shopstream.store.domain.model.Product;
import com.shopstream.store.domain.model.ProductStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class StockAndPricingPolicy {
    public void validatePurchase(Product product, int quantity) {
        if (quantity <= 0) {
            throw new InvalidRequestException("Quantity must be positive");
        }
        if (product.status() != ProductStatus.ACTIVE) {
            throw new InsufficientStockException("Product " + product.id() + " is not available for ordering");
        }
        if (product.stockLevel() < quantity) {
            throw new InsufficientStockException("Insufficient stock for product " + product.id());
        }
    }

    public BigDecimal lineTotal(Product product, int quantity) {
        validatePurchase(product, quantity);
        return product.price().multiply(BigDecimal.valueOf(quantity));
    }
}
