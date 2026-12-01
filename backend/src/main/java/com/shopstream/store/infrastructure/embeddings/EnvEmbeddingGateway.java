package com.shopstream.store.infrastructure.embeddings;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopstream.store.application.exception.EmbeddingProviderException;
import com.shopstream.store.application.port.EmbeddingGateway;
import com.shopstream.store.infrastructure.config.SearchProperties;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class EnvEmbeddingGateway implements EmbeddingGateway {
    private final SearchProperties properties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;
    private final AtomicInteger discoveredDimensions = new AtomicInteger();

    public EnvEmbeddingGateway(SearchProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(timeout())
                .build();
    }

    @Override
    public float[] embedText(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Text to embed must not be blank");
        }
        if (!isConfigured()) {
            throw new EmbeddingProviderException("Embedding provider is not configured");
        }

        String requestBody;
        try {
            requestBody = objectMapper.writeValueAsString(Map.of(
                    "model", properties.embeddingModel(),
                    "input", text));
        } catch (JsonProcessingException exception) {
            throw new EmbeddingProviderException("Could not serialize embedding request", exception);
        }

        HttpRequest httpRequest;
        try {
            HttpRequest.Builder request = HttpRequest.newBuilder()
                    .uri(URI.create(properties.embeddingApiUrl()))
                    .timeout(timeout())
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody));
            if (properties.embeddingApiKey() != null && !properties.embeddingApiKey().isBlank()) {
                request.header("Authorization", "Bearer " + properties.embeddingApiKey());
            }
            httpRequest = request.build();
        } catch (IllegalArgumentException exception) {
            throw new EmbeddingProviderException("Embedding provider request configuration is invalid", exception);
        }

        try {
            HttpResponse<String> response = httpClient.send(
                    httpRequest,
                    HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new EmbeddingProviderException("Embedding provider returned HTTP " + response.statusCode());
            }
            return parseEmbedding(response.body());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new EmbeddingProviderException("Embedding request was interrupted", exception);
        } catch (IOException exception) {
            throw new EmbeddingProviderException("Embedding provider request failed", exception);
        }
    }

    @Override
    public int dimensions() {
        return properties.embeddingDimensions() > 0
                ? properties.embeddingDimensions()
                : discoveredDimensions.get();
    }

    @Override
    public boolean isConfigured() {
        return properties.embeddingProvider() != null
                && !properties.embeddingProvider().isBlank()
                && !"none".equalsIgnoreCase(properties.embeddingProvider())
                && properties.embeddingApiUrl() != null
                && !properties.embeddingApiUrl().isBlank()
                && properties.embeddingModel() != null
                && !properties.embeddingModel().isBlank();
    }

    private float[] parseEmbedding(String body) {
        JsonNode root;
        try {
            root = objectMapper.readTree(body);
        } catch (IOException exception) {
            throw new EmbeddingProviderException("Embedding provider returned invalid JSON", exception);
        }
        JsonNode embedding = root.path("data").path(0).path("embedding");
        if (!embedding.isArray() || embedding.isEmpty()) {
            throw new EmbeddingProviderException("Embedding provider response did not contain a vector");
        }

        float[] vector = new float[embedding.size()];
        double normSquared = 0;
        for (int index = 0; index < embedding.size(); index++) {
            JsonNode value = embedding.get(index);
            if (!value.isNumber()) {
                throw new EmbeddingProviderException("Embedding provider returned a non-numeric vector value");
            }
            vector[index] = value.floatValue();
            if (!Float.isFinite(vector[index])) {
                throw new EmbeddingProviderException("Embedding provider returned a non-finite vector value");
            }
            normSquared += (double) vector[index] * vector[index];
        }
        if (normSquared == 0 || !Double.isFinite(normSquared)) {
            throw new EmbeddingProviderException("Embedding provider returned a zero-norm vector");
        }

        int configuredDimensions = properties.embeddingDimensions();
        if (configuredDimensions > 0 && vector.length != configuredDimensions) {
            throw new EmbeddingProviderException("Embedding vector dimension did not match configured dimensions");
        }
        int expectedDimensions = discoveredDimensions.get();
        if (expectedDimensions == 0) {
            discoveredDimensions.compareAndSet(0, vector.length);
            expectedDimensions = discoveredDimensions.get();
        }
        if (expectedDimensions != vector.length) {
            throw new EmbeddingProviderException("Embedding provider returned inconsistent vector dimensions");
        }
        return vector;
    }

    private Duration timeout() {
        return Duration.ofMillis(Math.max(100, properties.embeddingTimeoutMs()));
    }
}
