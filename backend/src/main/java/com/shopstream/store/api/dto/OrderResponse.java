package com.shopstream.store.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
        String orderNumber,
        String customerEmail,
        String status,
        BigDecimal subtotal,
        Instant createdAt,
        List<Line> lines) {
    public record Line(
            String productId,
            String productName,
            int quantity,
            BigDecimal unitPriceSnapshot,
            BigDecimal lineTotal) {
    }
}
