package com.shopstream.store.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record SemanticSearchRequest(
        @NotBlank String query,
        @Positive @Max(100) Integer limit) {
}
