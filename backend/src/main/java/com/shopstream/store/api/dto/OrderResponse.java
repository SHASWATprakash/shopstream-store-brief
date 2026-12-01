package com.shopstream.store.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
        String id,
        String customerId,
        String status,
        BigDecimal total,
        Instant createdAt,
        List<Line> items) {
    public record Line(String productId, String name, int quantity, BigDecimal unitPrice) {
    }
}
