package com.shopstream.store.infrastructure.discovery;

import com.shopstream.store.application.port.RelatedItemsProvider;
import com.shopstream.store.domain.model.Product;

import java.util.List;

public class VectorSimilarityRelatedProvider implements RelatedItemsProvider {
    @Override
    public List<Product> findRelated(Product product, int limit) {
        throw new UnsupportedOperationException("Vector similarity discovery has not been configured");
    }
}
