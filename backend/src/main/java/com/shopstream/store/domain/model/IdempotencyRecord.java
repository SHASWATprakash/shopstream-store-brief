package com.shopstream.store.domain.model;

import java.time.Instant;

public record IdempotencyRecord(String key, String orderId, Instant createdAt) {
}
