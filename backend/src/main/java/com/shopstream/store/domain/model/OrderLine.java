package com.shopstream.store.domain.model;

import java.math.BigDecimal;

public record OrderLine(String productId, String productName, int quantity, BigDecimal unitPrice) {
}
