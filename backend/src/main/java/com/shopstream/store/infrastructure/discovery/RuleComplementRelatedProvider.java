package com.shopstream.store.infrastructure.discovery;

import com.shopstream.store.application.port.RelatedItemsProvider;
import com.shopstream.store.domain.model.Product;

import java.util.List;

public class RuleComplementRelatedProvider implements RelatedItemsProvider {
    @Override
    public List<Product> findRelated(Product product, int limit) {
        throw new UnsupportedOperationException("Rule-based related-item discovery has not been configured");
    }
}
