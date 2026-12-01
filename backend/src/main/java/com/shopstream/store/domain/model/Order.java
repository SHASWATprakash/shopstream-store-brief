package com.shopstream.store.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record Order(
        String id,
        String customerId,
        OrderStatus status,
        BigDecimal total,
        Instant createdAt,
        List<OrderLine> lines) {
}
