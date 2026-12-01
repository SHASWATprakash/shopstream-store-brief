package com.shopstream.store.service;

import com.shopstream.store.application.exception.EmbeddingProviderException;
import com.shopstream.store.application.port.EmbeddingGateway;
import com.shopstream.store.application.policy.SimilarityCalculator;
import com.shopstream.store.domain.repository.ProductRepository;
import com.shopstream.store.fixtures.TestDataFactory;
import com.shopstream.store.infrastructure.embeddings.CatalogVectorIndexer;
import com.shopstream.store.infrastructure.embeddings.InMemoryVectorIndex;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CatalogVectorIndexerTest {
    @Test
    void clearsPartialIndexWhenExpectedProviderFailureOccurs() {
        ProductRepository productRepository = mock(ProductRepository.class);
        when(productRepository.findAll()).thenReturn(TestDataFactory.catalogProducts());
        AtomicInteger callCount = new AtomicInteger();
        EmbeddingGateway gateway = gateway(text -> {
            if (callCount.incrementAndGet() == 2) {
                throw new EmbeddingProviderException("provider unavailable");
            }
            return new float[]{1, 0};
        });
        InMemoryVectorIndex vectorIndex = new InMemoryVectorIndex(new SimilarityCalculator());

        new CatalogVectorIndexer(productRepository, gateway, vectorIndex).reindex();

        assertEquals(0, vectorIndex.size());
    }

    @Test
    void propagatesUnexpectedIndexingFailures() {
        ProductRepository productRepository = mock(ProductRepository.class);
        when(productRepository.findAll()).thenReturn(TestDataFactory.catalogProducts());
        EmbeddingGateway gateway = gateway(text -> {
            throw new IllegalStateException("unexpected application defect");
        });

        CatalogVectorIndexer indexer = new CatalogVectorIndexer(
                productRepository,
                gateway,
                new InMemoryVectorIndex(new SimilarityCalculator()));

        assertThrows(IllegalStateException.class, indexer::reindex);
    }

    private EmbeddingGateway gateway(EmbeddingFunction embedder) {
        return new EmbeddingGateway() {
            @Override
            public float[] embedText(String text) {
                return embedder.embed(text);
            }

            @Override
            public int dimensions() {
                return 2;
            }

            @Override
            public boolean isConfigured() {
                return true;
            }
        };
    }

    @FunctionalInterface
    private interface EmbeddingFunction {
        float[] embed(String text);
    }
}
