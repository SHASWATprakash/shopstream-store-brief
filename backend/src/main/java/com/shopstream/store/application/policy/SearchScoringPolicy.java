package com.shopstream.store.application.policy;

import com.shopstream.store.domain.model.Product;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class SearchScoringPolicy {
    private static final Set<String> STOP_WORDS = Set.of(
            "a", "an", "and", "for", "i", "in", "of", "on", "or", "someone", "the", "to", "who", "with");
    private static final Map<String, Set<String>> QUERY_SYNONYMS = Map.of(
            "listen", Set.of("audio"),
            "commute", Set.of("travel"),
            "run", Set.of("athletic"));
    private static final Map<String, Set<String>> COMPLEMENTARY_TAGS = Map.of(
            "commute", Set.of("travel", "power"),
            "wireless", Set.of("travel", "power"),
            "coffee", Set.of("kitchen"),
            "running", Set.of("accessory"));

    public double keywordScore(String query, Product product) {
        Set<String> nameTerms = tokens(product.name());
        Set<String> tagTerms = tokens(String.join(" ", product.tags()));
        Set<String> descriptionTerms = tokens(product.shortDescription() + " " + product.description());
        double score = 0;
        for (String term : tokens(query)) {
            score += weight(term, nameTerms) * 3;
            score += weight(term, tagTerms) * 2;
            score += weight(term, descriptionTerms);
            for (String synonym : QUERY_SYNONYMS.getOrDefault(term, Set.of())) {
                score += weight(synonym, nameTerms) * 2.4;
                score += weight(synonym, tagTerms) * 1.6;
                score += weight(synonym, descriptionTerms) * 0.8;
            }
        }
        return score;
    }

    public double relatedScore(Product source, Product candidate) {
        Set<String> sourceTags = tokens(String.join(" ", source.tags()));
        Set<String> candidateTags = tokens(String.join(" ", candidate.tags()));
        long sharedTags = sourceTags.stream().filter(candidateTags::contains).count();
        long sharedTerms = tokens(source.name() + " " + source.shortDescription()).stream()
                .filter(tokens(candidate.name() + " " + candidate.shortDescription())::contains)
                .count();
        return sharedTags * 3.0
                + sharedTerms
                + (source.category() == candidate.category() ? 1.0 : 0.0);
    }

    public double complementScore(Product source, Product candidate) {
        Set<String> sourceTags = tokens(String.join(" ", source.tags()));
        Set<String> candidateTags = tokens(String.join(" ", candidate.tags()));
        double score = sourceTags.stream()
                .flatMap(tag -> COMPLEMENTARY_TAGS.getOrDefault(tag, Set.of()).stream())
                .filter(candidateTags::contains)
                .count() * 5.0;
        if (source.category() != candidate.category()) {
            score += 1.0;
        }
        return score;
    }

    private double weight(String term, Set<String> productTerms) {
        return productTerms.contains(term) ? 1.0 : 0.0;
    }

    private Set<String> tokens(String text) {
        return Arrays.stream(text.toLowerCase(java.util.Locale.ROOT).split("[^\\p{L}\\p{N}]+"))
                .map(this::normalize)
                .filter(token -> !token.isBlank() && !STOP_WORDS.contains(token))
                .collect(Collectors.toSet());
    }

    private String normalize(String token) {
        return switch (token) {
            case "commuting", "commutes", "commuted" -> "commute";
            case "running", "runs", "runner", "runners" -> "run";
            case "listening", "listened" -> "listen";
            default -> token;
        };
    }
}
