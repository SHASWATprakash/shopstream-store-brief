package com.shopstream.store.api.dto;

import java.util.List;

public record SemanticSearchResponse(String query, List<ProductResponse> results) {
}
