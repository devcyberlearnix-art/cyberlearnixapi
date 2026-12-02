package com.lms.aiservice.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EmbeddingServiceTest {

    private EmbeddingService embeddingService;

    @BeforeEach
    void setUp() {
        embeddingService = new EmbeddingService();
    }

    @Test
    @DisplayName("Should generate 1536-dimensional L2-normalized vector string")
    void testEmbeddingDimensionsAndFormat() {
        String vectorStr = embeddingService.generateEmbedding("Java Collections Framework and HashMap internal hashing");

        assertThat(vectorStr).startsWith("[");
        assertThat(vectorStr).endsWith("]");

        String[] elements = vectorStr.substring(1, vectorStr.length() - 1).split(",");
        assertThat(elements).hasSize(EmbeddingService.EMBEDDING_DIMENSION);

        // Verify L2 normalization
        double sumSq = 0.0;
        for (String el : elements) {
            double val = Double.parseDouble(el);
            sumSq += val * val;
        }
        assertThat(sumSq).isBetween(0.99, 1.01);
    }

    @Test
    @DisplayName("Should produce identical vectors for identical text (deterministic)")
    void testDeterministicConsistency() {
        String text = "Spring Boot dependency injection and autowiring";
        String vec1 = embeddingService.generateEmbedding(text);
        String vec2 = embeddingService.generateEmbedding(text);

        assertThat(vec1).isEqualTo(vec2);
    }

    @Test
    @DisplayName("Should produce higher cosine similarity for semantically related texts")
    void testSemanticProximity() {
        float[] vJava1 = embeddingService.generateDeterministicSemanticVector("Java HashMap and ConcurrentHashMap collections");
        float[] vJava2 = embeddingService.generateDeterministicSemanticVector("Java HashMap collision handling and bucket indexing");
        float[] vCooking = embeddingService.generateDeterministicSemanticVector("Baking chocolate cake with strawberry frosting");

        double simRelated = cosineSimilarity(vJava1, vJava2);
        double simUnrelated = cosineSimilarity(vJava1, vCooking);

        assertThat(simRelated).isGreaterThan(simUnrelated);
    }

    private double cosineSimilarity(float[] a, float[] b) {
        double dot = 0.0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
        }
        return dot;
    }
}

