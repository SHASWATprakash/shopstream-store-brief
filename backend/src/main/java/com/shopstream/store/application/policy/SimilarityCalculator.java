package com.shopstream.store.application.policy;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SimilarityCalculator {
    public double cosineSimilarity(List<Float> left, List<Float> right) {
        if (left.size() != right.size()) {
            throw new IllegalArgumentException("Embedding vectors must have equal dimensions");
        }
        float[] leftVector = new float[left.size()];
        float[] rightVector = new float[right.size()];
        for (int index = 0; index < left.size(); index++) {
            leftVector[index] = left.get(index);
            rightVector[index] = right.get(index);
        }
        return cosineSimilarity(leftVector, rightVector);
    }

    public double cosineSimilarity(float[] left, float[] right) {
        if (left.length != right.length) {
            throw new IllegalArgumentException("Embedding vectors must have equal dimensions");
        }
        if (left.length == 0) {
            throw new IllegalArgumentException("Embedding vectors must not be empty");
        }
        double dotProduct = 0;
        double leftMagnitude = 0;
        double rightMagnitude = 0;
        for (int index = 0; index < left.length; index++) {
            double leftValue = left[index];
            double rightValue = right[index];
            if (!Double.isFinite(leftValue) || !Double.isFinite(rightValue)) {
                throw new IllegalArgumentException("Embedding vector values must be finite");
            }
            dotProduct += leftValue * rightValue;
            leftMagnitude += leftValue * leftValue;
            rightMagnitude += rightValue * rightValue;
        }
        if (leftMagnitude == 0 || rightMagnitude == 0) {
            return 0;
        }
        return dotProduct / (Math.sqrt(leftMagnitude) * Math.sqrt(rightMagnitude));
    }

    public double norm(float[] vector) {
        double magnitude = 0;
        for (float value : vector) {
            if (!Float.isFinite(value)) {
                return Double.NaN;
            }
            magnitude += (double) value * value;
        }
        return Math.sqrt(magnitude);
    }
}
