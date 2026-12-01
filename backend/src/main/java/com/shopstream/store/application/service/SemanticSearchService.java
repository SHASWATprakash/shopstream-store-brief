package com.shopstream.store.application.service;

import com.shopstream.store.api.dto.ProductResponse;
import com.shopstream.store.api.dto.SearchMode;
import com.shopstream.store.api.dto.SemanticSearchResponse;
import com.shopstream.store.api.dto.SemanticSearchResult;
import com.shopstream.store.api.mapper.StorefrontMapper;
import com.shopstream.store.application.exception.EmbeddingProviderException;
import com.shopstream.store.application.port.EmbeddingGateway;
import com.shopstream.store.application.policy.SearchScoringPolicy;
import com.shopstream.store.domain.model.Product;
import com.shopstream.store.domain.model.ProductStatus;
import com.shopstream.store.domain.repository.ProductRepository;
import com.shopstream.store.infrastructure.embeddings.InMemoryVectorIndex;
import com.shopstream.store.infrastructure.embeddings.VectorIndexException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class SemanticSearchService {
    private static final Logger logger = LoggerFactory.getLogger(SemanticSearchService.class);
    private static final int DEFAULT_LIMIT = 10;
    private static final int MAX_LIMIT = 100;

    private final EmbeddingGateway embeddingGateway;
    private final ProductRepository productRepository;
    private final InMemoryVectorIndex vectorIndex;
    private final SearchScoringPolicy scoringPolicy;
    private final StorefrontMapper storefrontMapper;

    public SemanticSearchService(
            EmbeddingGateway embeddingGateway,
            ProductRepository productRepository,
            InMemoryVectorIndex vectorIndex,
            SearchScoringPolicy scoringPolicy,
            StorefrontMapper storefrontMapper) {
        this.embeddingGateway = embeddingGateway;
        this.productRepository = productRepository;
        this.vectorIndex = vectorIndex;
        this.scoringPolicy = scoringPolicy;
        this.storefrontMapper = storefrontMapper;
    }

    @Transactional(readOnly = true)
    public SemanticSearchResponse search(String query, Integer requestedLimit) {
        int limit = requestedLimit == null ? DEFAULT_LIMIT : Math.min(Math.max(1, requestedLimit), MAX_LIMIT);
        List<Product> products = productRepository.findAll().stream()
                .filter(product -> product.status() == ProductStatus.ACTIVE)
                .toList();

        if (!embeddingGateway.isConfigured()) {
            return keywordFallback(query, limit, products);
        }

        float[] queryVector;
        try {
            queryVector = embeddingGateway.embedText(query);
            int expectedDimensions = embeddingGateway.dimensions();
            if (expectedDimensions > 0 && queryVector.length != expectedDimensions) {
                throw new EmbeddingProviderException(
                        "Query embedding dimension did not match configured dimensions");
            }
        } catch (EmbeddingProviderException exception) {
            return keywordFallbackAfterFailure(query, limit, products, exception);
        }

        List<ScoredProduct> ranked;
        try {
            ranked = products.stream()
                    .filter(product -> vectorIndex.contains(product.id()))
                    .map(product -> new ScoredProduct(
                            product,
                            vectorIndex.similarity(product.id(), queryVector)))
                    .sorted(Comparator.comparingDouble(ScoredProduct::score).reversed()
                            .thenComparing(item -> item.product().id()))
                    .limit(limit)
                    .toList();
            if (ranked.isEmpty()) {
                throw new VectorIndexException("No catalog vectors are available");
            }
        } catch (VectorIndexException exception) {
            return keywordFallbackAfterFailure(query, limit, products, exception);
        }
        return response(query, SearchMode.SEMANTIC, ranked);
    }

    private SemanticSearchResponse keywordFallbackAfterFailure(
            String query,
            int limit,
            List<Product> products,
            RuntimeException exception) {
        logger.warn("Semantic search is unavailable; using keyword fallback", exception);
        return keywordFallback(query, limit, products);
    }

    private SemanticSearchResponse keywordFallback(String query, int limit, List<Product> products) {
        List<ScoredProduct> ranked = products.stream()
                .map(product -> new ScoredProduct(product, scoringPolicy.keywordScore(query, product)))
                .filter(item -> item.score() > 0)
                .sorted(Comparator.comparingDouble(ScoredProduct::score).reversed()
                        .thenComparing(item -> item.product().id()))
                .limit(limit)
                .toList();
        return response(query, SearchMode.KEYWORD_FALLBACK, ranked);
    }

    private SemanticSearchResponse response(String query, SearchMode mode, List<ScoredProduct> ranked) {
        List<SemanticSearchResult> results = java.util.stream.IntStream.range(0, ranked.size())
                .mapToObj(index -> {
                    ScoredProduct item = ranked.get(index);
                    ProductResponse product = storefrontMapper.toProductResponse(item.product());
                    return new SemanticSearchResult(product, item.score(), index + 1);
                })
                .toList();
        return new SemanticSearchResponse(query, mode, results);
    }

    private record ScoredProduct(Product product, double score) {
    }
}
