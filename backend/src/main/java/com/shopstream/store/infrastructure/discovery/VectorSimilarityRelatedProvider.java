package com.shopstream.store.infrastructure.discovery;

import com.shopstream.store.application.port.RelatedItemsProvider;
import com.shopstream.store.application.policy.SearchScoringPolicy;
import com.shopstream.store.domain.model.Product;
import com.shopstream.store.domain.model.ProductStatus;
import com.shopstream.store.domain.repository.ProductRepository;
import com.shopstream.store.infrastructure.embeddings.InMemoryVectorIndex;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component("vectorSimilarityRelatedProvider")
public class VectorSimilarityRelatedProvider implements RelatedItemsProvider {
    private final ProductRepository productRepository;
    private final InMemoryVectorIndex vectorIndex;
    private final SearchScoringPolicy scoringPolicy;

    public VectorSimilarityRelatedProvider(
            ProductRepository productRepository,
            InMemoryVectorIndex vectorIndex,
            SearchScoringPolicy scoringPolicy) {
        this.productRepository = productRepository;
        this.vectorIndex = vectorIndex;
        this.scoringPolicy = scoringPolicy;
    }

    @Override
    public List<Product> findRelated(Product product, int limit) {
        return productRepository.findAll().stream()
                .filter(candidate -> !candidate.id().equals(product.id()))
                .filter(candidate -> candidate.status() == ProductStatus.ACTIVE)
                .sorted(Comparator.comparingDouble((Product candidate) -> score(product, candidate)).reversed()
                        .thenComparing(Product::id))
                .limit(limit)
                .toList();
    }

    private double score(Product source, Product candidate) {
        if (vectorIndex.contains(source.id()) && vectorIndex.contains(candidate.id())) {
            return vectorIndex.similarityBetween(source.id(), candidate.id());
        }
        return scoringPolicy.relatedScore(source, candidate);
    }
}
