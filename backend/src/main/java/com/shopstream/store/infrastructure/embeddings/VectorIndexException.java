package com.shopstream.store.infrastructure.embeddings;

public class VectorIndexException extends IllegalArgumentException {
    public VectorIndexException(String message) {
        super(message);
    }

    public VectorIndexException(String message, Throwable cause) {
        super(message, cause);
    }
}
