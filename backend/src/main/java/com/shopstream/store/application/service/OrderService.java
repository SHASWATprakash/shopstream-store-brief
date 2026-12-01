package com.shopstream.store.application.service;

import com.shopstream.store.domain.repository.IdempotencyRecordRepository;
import com.shopstream.store.domain.repository.OrderRepository;
import com.shopstream.store.domain.repository.ProductRepository;

public class OrderService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final IdempotencyRecordRepository idempotencyRecordRepository;

    public OrderService(
            OrderRepository orderRepository,
            ProductRepository productRepository,
            IdempotencyRecordRepository idempotencyRecordRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.idempotencyRecordRepository = idempotencyRecordRepository;
    }
}
