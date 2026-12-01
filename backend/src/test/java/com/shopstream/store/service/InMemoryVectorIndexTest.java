package com.shopstream.store.service;

import com.shopstream.store.application.policy.SimilarityCalculator;
import com.shopstream.store.infrastructure.embeddings.InMemoryVectorIndex;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class InMemoryVectorIndexTest {
    private final InMemoryVectorIndex index = new InMemoryVectorIndex(new SimilarityCalculator());

    @Test
    void rejectsZeroNormAndInconsistentDimensionVectors() {
        assertThrows(IllegalArgumentException.class, () -> index.put("zero", new float[]{0, 0}));
        index.put("first", new float[]{1, 0});
        assertThrows(IllegalArgumentException.class, () -> index.put("second", new float[]{1, 0, 0}));
        assertThrows(IllegalArgumentException.class, () -> index.similarity("first", new float[]{1}));
    }
}
