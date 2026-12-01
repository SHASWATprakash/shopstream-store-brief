package com.shopstream.store.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "idempotency_records")
public class IdempotencyRecord {
    @Id
    @Column(name = "idempotency_key", nullable = false, length = 128)
    private String key;

    @Column(name = "order_number", nullable = false, length = 40)
    private String orderNumber;

    @Column(name = "request_hash", nullable = false, length = 64)
    private String requestHash;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected IdempotencyRecord() {
    }

    public IdempotencyRecord(String key, String orderNumber, String requestHash, Instant createdAt) {
        this.key = key;
        this.orderNumber = orderNumber;
        this.requestHash = requestHash;
        this.createdAt = createdAt;
    }

    public String key() {
        return key;
    }

    public String orderNumber() {
        return orderNumber;
    }

    public String requestHash() {
        return requestHash;
    }

    public Instant createdAt() {
        return createdAt;
    }
}
