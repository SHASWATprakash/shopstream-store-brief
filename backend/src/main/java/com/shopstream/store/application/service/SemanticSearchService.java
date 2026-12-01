package com.shopstream.store.application.service;

import com.shopstream.store.application.port.EmbeddingGateway;
import com.shopstream.store.domain.repository.ProductRepository;

public class SemanticSearchService {
    private final EmbeddingGateway embeddingGateway;
    private final ProductRepository productRepository;

    public SemanticSearchService(EmbeddingGateway embeddingGateway, ProductRepository productRepository) {
        this.embeddingGateway = embeddingGateway;
        this.productRepository = productRepository;
    }
}
