package com.shopstream.store.service;

import com.shopstream.store.api.dto.SearchMode;
import com.shopstream.store.api.mapper.StorefrontMapper;
import com.shopstream.store.application.exception.EmbeddingProviderException;
import com.shopstream.store.application.port.EmbeddingGateway;
import com.shopstream.store.application.policy.SearchScoringPolicy;
import com.shopstream.store.application.policy.SimilarityCalculator;
import com.shopstream.store.application.service.SemanticSearchService;
import com.shopstream.store.domain.repository.ProductRepository;
import com.shopstream.store.fixtures.TestDataFactory;
import com.shopstream.store.infrastructure.embeddings.CatalogVectorIndexer;
import com.shopstream.store.infrastructure.embeddings.InMemoryVectorIndex;
import com.shopstream.store.infrastructure.embeddings.VectorIndexException;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SemanticSearchServiceTest {
    @Test
    void ranksTheDemoQueriesWithSemanticVectors() {
        ProductRepository productRepository = mock(ProductRepository.class);
        when(productRepository.findAll()).thenReturn(TestDataFactory.catalogProducts());
        InMemoryVectorIndex vectorIndex = new InMemoryVectorIndex(new SimilarityCalculator());
        EmbeddingGateway gateway = new DemoEmbeddingGateway();
        new CatalogVectorIndexer(productRepository, gateway, vectorIndex).reindex();
        SemanticSearchService service = new SemanticSearchService(
                gateway,
                productRepository,
                vectorIndex,
                new SearchScoringPolicy(),
                new StorefrontMapper());

        var commuteResults = service.search("wireless listening for commuting", 3);
        assertEquals(SearchMode.SEMANTIC, commuteResults.searchMode());
        assertEquals("PRD-001", commuteResults.results().get(0).product().id());
        var runningGiftResults = service.search("gift for someone who runs", 3);
        assertTrue(Set.of("PRD-004", "PRD-008").contains(runningGiftResults.results().get(0).product().id()));
        assertEquals("PRD-005",
                service.search("morning coffee ritual", 3).results().get(0).product().id());
    }

    @Test
    void fallsBackToKeywordSearchWhenEmbeddingProviderFails() {
        ProductRepository productRepository = mock(ProductRepository.class);
        when(productRepository.findAll()).thenReturn(TestDataFactory.catalogProducts());
        EmbeddingGateway failingGateway = new EmbeddingGateway() {
            @Override
            public float[] embedText(String text) {
                throw new EmbeddingProviderException("provider unavailable");
            }

            @Override
            public int dimensions() {
                return 0;
            }

            @Override
            public boolean isConfigured() {
                return true;
            }
        };
        SemanticSearchService service = new SemanticSearchService(
                failingGateway,
                productRepository,
                new InMemoryVectorIndex(new SimilarityCalculator()),
                new SearchScoringPolicy(),
                new StorefrontMapper());

        var response = service.search("wireless listening for commuting", 3);

        assertEquals(SearchMode.KEYWORD_FALLBACK, response.searchMode());
        assertEquals("PRD-001", response.results().get(0).product().id());
    }

    @Test
    void fallsBackWhenVectorIndexIsUnavailable() {
        ProductRepository productRepository = mock(ProductRepository.class);
        when(productRepository.findAll()).thenReturn(TestDataFactory.catalogProducts());
        InMemoryVectorIndex failingIndex = new InMemoryVectorIndex(new SimilarityCalculator()) {
            @Override
            public boolean contains(String id) {
                return true;
            }

            @Override
            public double similarity(String id, float[] queryVector) {
                throw new VectorIndexException("index unavailable");
            }
        };
        SemanticSearchService service = new SemanticSearchService(
                new DemoEmbeddingGateway(),
                productRepository,
                failingIndex,
                new SearchScoringPolicy(),
                new StorefrontMapper());

        var response = service.search("wireless listening for commuting", 3);

        assertEquals(SearchMode.KEYWORD_FALLBACK, response.searchMode());
        assertEquals("PRD-001", response.results().get(0).product().id());
    }

    @Test
    void propagatesUnexpectedEmbeddingRuntimeFailures() {
        ProductRepository productRepository = mock(ProductRepository.class);
        when(productRepository.findAll()).thenReturn(TestDataFactory.catalogProducts());
        EmbeddingGateway brokenGateway = new EmbeddingGateway() {
            @Override
            public float[] embedText(String text) {
                throw new IllegalStateException("unexpected application defect");
            }

            @Override
            public int dimensions() {
                return 0;
            }

            @Override
            public boolean isConfigured() {
                return true;
            }
        };
        SemanticSearchService service = new SemanticSearchService(
                brokenGateway,
                productRepository,
                new InMemoryVectorIndex(new SimilarityCalculator()),
                new SearchScoringPolicy(),
                new StorefrontMapper());

        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalStateException.class,
                () -> service.search("wireless listening for commuting", 3));
    }

    private static class DemoEmbeddingGateway implements EmbeddingGateway {
        @Override
        public float[] embedText(String text) {
            String normalized = text.toLowerCase(java.util.Locale.ROOT);
            float[] vector = new float[7];
            if (containsAny(normalized, "wireless", "earbuds", "audio", "listening")) {
                vector[0] = 1;
            }
            if (normalized.contains("commut") || normalized.contains("travel")) {
                vector[1] = 1;
            }
            if (normalized.contains("run") || normalized.contains("athletic")) {
                vector[2] = 1;
            }
            if (normalized.contains("gift")) {
                vector[3] = 1;
            }
            if (normalized.contains("coffee") || normalized.contains("ritual") || normalized.contains("morning")) {
                vector[4] = 1;
            }
            if (normalized.contains("power") || normalized.contains("charger")) {
                vector[5] = 1;
            }
            if (containsAny(normalized, "hub", "usb", "desk", "laptop")) {
                vector[6] = 1;
            }
            return vector;
        }

        @Override
        public int dimensions() {
            return 7;
        }

        @Override
        public boolean isConfigured() {
            return true;
        }

        private boolean containsAny(String text, String... values) {
            return java.util.Arrays.stream(values).anyMatch(text::contains);
        }
    }
}
