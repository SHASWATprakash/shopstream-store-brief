package com.shopstream.store.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "storefront.search")
public record SearchProperties(
        String embeddingProvider,
        String embeddingApiUrl,
        String embeddingModel,
        String embeddingApiKey,
        int embeddingDimensions,
        int embeddingTimeoutMs,
        String llmProvider,
        String llmApiUrl,
        String llmModel,
        String llmApiKey) {
}
