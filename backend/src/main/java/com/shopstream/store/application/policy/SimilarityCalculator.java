package com.shopstream.store.application.policy;

import java.util.List;

public class SimilarityCalculator {
    public double cosineSimilarity(List<Float> left, List<Float> right) {
        if (left.size() != right.size()) {
            throw new IllegalArgumentException("Embedding vectors must have equal dimensions");
        }
        double dotProduct = 0;
        double leftMagnitude = 0;
        double rightMagnitude = 0;
        for (int index = 0; index < left.size(); index++) {
            double leftValue = left.get(index);
            double rightValue = right.get(index);
            dotProduct += leftValue * rightValue;
            leftMagnitude += leftValue * leftValue;
            rightMagnitude += rightValue * rightValue;
        }
        if (leftMagnitude == 0 || rightMagnitude == 0) {
            return 0;
        }
        return dotProduct / (Math.sqrt(leftMagnitude) * Math.sqrt(rightMagnitude));
    }
}
