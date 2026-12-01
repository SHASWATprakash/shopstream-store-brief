package com.shopstream.store.service;

import com.shopstream.store.application.policy.SimilarityCalculator;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SimilarityCalculatorTest {
    private final SimilarityCalculator calculator = new SimilarityCalculator();

    @Test
    void calculatesCosineSimilarity() {
        assertEquals(1.0, calculator.cosineSimilarity(List.of(1.0f, 0.0f), List.of(1.0f, 0.0f)));
    }

    @Test
    void rejectsVectorsWithDifferentDimensions() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.cosineSimilarity(List.of(1.0f), List.of(1.0f, 0.0f)));
    }
}
