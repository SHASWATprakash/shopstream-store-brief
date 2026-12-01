package com.shopstream.store.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record SemanticSearchRequest(
        @NotBlank @Size(max = 300) String query,
        @Positive @Max(100) Integer limit) {
}
