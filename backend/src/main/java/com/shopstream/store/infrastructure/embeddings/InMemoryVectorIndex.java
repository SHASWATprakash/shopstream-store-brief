package com.shopstream.store.infrastructure.embeddings;

import com.shopstream.store.application.policy.SimilarityCalculator;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryVectorIndex {
    private final Map<String, float[]> vectors = new ConcurrentHashMap<>();
    private final SimilarityCalculator similarityCalculator;
    private volatile int dimensions;

    public InMemoryVectorIndex(SimilarityCalculator similarityCalculator) {
        this.similarityCalculator = similarityCalculator;
    }

    public synchronized void put(String id, float[] vector) {
        validateVector(vector);
        if (dimensions != 0 && dimensions != vector.length) {
            throw new IllegalArgumentException("Indexed embedding vectors must have equal dimensions");
        }
        dimensions = vector.length;
        vectors.put(id, vector.clone());
    }

    public synchronized void clear() {
        vectors.clear();
        dimensions = 0;
    }

    public boolean contains(String id) {
        return vectors.containsKey(id);
    }

    public int size() {
        return vectors.size();
    }

    public double similarity(String id, float[] queryVector) {
        validateVector(queryVector);
        float[] vector = vectors.get(id);
        return vector == null ? 0 : similarityCalculator.cosineSimilarity(vector, queryVector);
    }

    public double similarityBetween(String leftId, String rightId) {
        float[] left = vectors.get(leftId);
        float[] right = vectors.get(rightId);
        return left == null || right == null ? 0 : similarityCalculator.cosineSimilarity(left, right);
    }

    public List<RankedVector> rank(float[] queryVector) {
        validateVector(queryVector);
        return vectors.entrySet().stream()
                .map(entry -> new RankedVector(
                        entry.getKey(),
                        similarityCalculator.cosineSimilarity(entry.getValue(), queryVector)))
                .sorted(Comparator.comparingDouble(RankedVector::score).reversed()
                        .thenComparing(RankedVector::id))
                .toList();
    }

    private void validateVector(float[] vector) {
        if (vector == null || vector.length == 0) {
            throw new IllegalArgumentException("Embedding vector must not be empty");
        }
        for (float value : vector) {
            if (!Float.isFinite(value)) {
                throw new IllegalArgumentException("Embedding vector values must be finite");
            }
        }
        if (similarityCalculator.norm(vector) == 0) {
            throw new IllegalArgumentException("Embedding vector must have a non-zero norm");
        }
    }

    public record RankedVector(String id, double score) {
    }
}
