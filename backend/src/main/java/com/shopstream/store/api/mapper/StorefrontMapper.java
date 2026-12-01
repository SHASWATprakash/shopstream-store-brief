package com.shopstream.store.api.mapper;

import com.shopstream.store.api.dto.OrderResponse;
import com.shopstream.store.api.dto.ProductResponse;
import com.shopstream.store.api.dto.RelatedItemResponse;
import com.shopstream.store.domain.model.Order;
import com.shopstream.store.domain.model.OrderLine;
import com.shopstream.store.domain.model.Product;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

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

    public RelatedItemResponse toRelatedItemResponse(Product product, String reason) {
        return new RelatedItemResponse(product.id(), product.name(), product.price(), reason);
    }

    public OrderResponse toOrderResponse(Order order) {
        List<OrderResponse.Line> lines = order.lines().stream()
                .map(this::toOrderLineResponse)
                .toList();
        return new OrderResponse(
                order.orderNumber(),
                order.customerEmail(),
                order.status().name(),
                order.subtotal(),
                order.createdAt(),
                lines);
    }

    private OrderResponse.Line toOrderLineResponse(OrderLine line) {
        return new OrderResponse.Line(
                line.product().id(),
                line.productNameSnapshot(),
                line.quantity(),
                line.unitPriceSnapshot(),
                line.unitPriceSnapshot().multiply(BigDecimal.valueOf(line.quantity())));
    }
}
