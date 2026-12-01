package com.shopstream.store.domain.repository;

import com.shopstream.store.domain.model.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {
    Optional<Product> findById(String id);

    List<Product> findAll();
}
