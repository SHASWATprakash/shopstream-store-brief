package com.shopstream.store.infrastructure.discovery;

import com.shopstream.store.application.port.RelatedItemsProvider;
import com.shopstream.store.application.policy.SearchScoringPolicy;
import com.shopstream.store.domain.model.Product;
import com.shopstream.store.domain.model.ProductStatus;
import com.shopstream.store.domain.repository.ProductRepository;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component("ruleComplementRelatedProvider")
public class RuleComplementRelatedProvider implements RelatedItemsProvider {
    private final ProductRepository productRepository;
    private final SearchScoringPolicy scoringPolicy;

    public RuleComplementRelatedProvider(
            ProductRepository productRepository,
            SearchScoringPolicy scoringPolicy) {
        this.productRepository = productRepository;
        this.scoringPolicy = scoringPolicy;
    }

    @Override
    public List<Product> findRelated(Product product, int limit) {
        return productRepository.findAll().stream()
                .filter(candidate -> !candidate.id().equals(product.id()))
                .filter(candidate -> candidate.status() == ProductStatus.ACTIVE)
                .sorted(Comparator.comparingDouble((Product candidate) ->
                                scoringPolicy.complementScore(product, candidate)).reversed()
                        .thenComparing(Product::id))
                .limit(limit)
                .toList();
    }
}
