package com.shopstream.store.domain.repository;

import com.shopstream.store.domain.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, String> {
}
