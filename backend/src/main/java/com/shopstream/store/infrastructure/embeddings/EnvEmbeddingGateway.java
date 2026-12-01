package com.shopstream.store.infrastructure.embeddings;

import com.shopstream.store.application.port.EmbeddingGateway;
import com.shopstream.store.infrastructure.config.SearchProperties;

import java.util.List;

public class EnvEmbeddingGateway implements EmbeddingGateway {
    private final SearchProperties properties;

    public EnvEmbeddingGateway(SearchProperties properties) {
        this.properties = properties;
    }

    @Override
    public List<Float> embed(String text) {
        throw new UnsupportedOperationException("Configure an embedding provider before enabling semantic search");
    }
}
