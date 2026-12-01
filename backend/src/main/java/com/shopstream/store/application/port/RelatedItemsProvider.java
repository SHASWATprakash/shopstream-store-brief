package com.shopstream.store.application.port;

import com.shopstream.store.domain.model.Product;

import java.util.List;

public interface RelatedItemsProvider {
    List<Product> findRelated(Product product, int limit);
}
