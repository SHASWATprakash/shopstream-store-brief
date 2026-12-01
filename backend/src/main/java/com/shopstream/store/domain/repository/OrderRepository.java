package com.shopstream.store.domain.repository;

import com.shopstream.store.domain.model.Order;

import java.util.Optional;

public interface OrderRepository {
    Optional<Order> findById(String id);

    Order save(Order order);
}
