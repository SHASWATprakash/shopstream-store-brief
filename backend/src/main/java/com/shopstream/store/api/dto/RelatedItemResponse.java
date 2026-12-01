package com.shopstream.store.api.dto;

import java.math.BigDecimal;

public record RelatedItemResponse(
        String productId,
        String name,
        BigDecimal price,
        String reason) {
}
