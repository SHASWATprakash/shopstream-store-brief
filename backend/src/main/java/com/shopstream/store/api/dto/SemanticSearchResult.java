package com.shopstream.store.api.dto;

public record SemanticSearchResult(ProductResponse product, double score, int rank) {
}
