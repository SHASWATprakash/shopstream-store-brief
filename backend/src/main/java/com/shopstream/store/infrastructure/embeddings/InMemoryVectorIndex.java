package com.shopstream.store.infrastructure.embeddings;

import com.shopstream.store.application.policy.SimilarityCalculator;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryVectorIndex {
    private final Map<String, List<Float>> vectors = new ConcurrentHashMap<>();
    private final SimilarityCalculator similarityCalculator = new SimilarityCalculator();

    public void put(String id, List<Float> vector) {
        vectors.put(id, List.copyOf(vector));
    }

    public double similarity(String id, List<Float> queryVector) {
        List<Float> vector = vectors.get(id);
        return vector == null ? 0 : similarityCalculator.cosineSimilarity(vector, queryVector);
    }
}
