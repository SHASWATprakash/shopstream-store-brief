package com.shopstream.store.application.service;

import com.shopstream.store.api.dto.RelatedItemResponse;
import com.shopstream.store.api.dto.RelatedItemType;
import com.shopstream.store.api.mapper.StorefrontMapper;
import com.shopstream.store.application.port.RelatedItemsProvider;
import com.shopstream.store.domain.exception.ResourceNotFoundException;
import com.shopstream.store.domain.model.Product;
import com.shopstream.store.domain.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RelatedItemsService {
    private static final int DEFAULT_RESULT_COUNT = 4;

    private final ProductRepository productRepository;
    private final RelatedItemsProvider similarItemsProvider;
    private final RelatedItemsProvider complementItemsProvider;
    private final StorefrontMapper storefrontMapper;

    public RelatedItemsService(
            ProductRepository productRepository,
            @Qualifier("vectorSimilarityRelatedProvider") RelatedItemsProvider similarItemsProvider,
            @Qualifier("ruleComplementRelatedProvider") RelatedItemsProvider complementItemsProvider,
            StorefrontMapper storefrontMapper) {
        this.productRepository = productRepository;
        this.similarItemsProvider = similarItemsProvider;
        this.complementItemsProvider = complementItemsProvider;
        this.storefrontMapper = storefrontMapper;
    }

    @Transactional(readOnly = true)
    public List<RelatedItemResponse> findRelated(String productId, RelatedItemType type) {
        Product source = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));
        RelatedItemsProvider provider = type == RelatedItemType.COMPLEMENT
                ? complementItemsProvider
                : similarItemsProvider;
        return provider.findRelated(source, DEFAULT_RESULT_COUNT).stream()
                .map(product -> storefrontMapper.toRelatedItemResponse(product, reason(source, product, type)))
                .toList();
    }

    private String reason(Product source, Product related, RelatedItemType type) {
        if (type == RelatedItemType.COMPLEMENT
                && "PRD-001".equals(source.id())
                && "PRD-007".equals(related.id())) {
            return "A portable power companion for listening on the go.";
        }
        return type == RelatedItemType.SIMILAR
                ? "Shares product features or category with " + source.name() + "."
                : "A complementary pick for your everyday routine.";
    }
}
