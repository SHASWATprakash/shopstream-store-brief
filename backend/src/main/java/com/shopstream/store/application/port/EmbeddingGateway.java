package com.shopstream.store.application.port;

public interface EmbeddingGateway {
    float[] embedText(String text);

    int dimensions();

    default boolean isConfigured() {
        return dimensions() > 0;
    }
}
