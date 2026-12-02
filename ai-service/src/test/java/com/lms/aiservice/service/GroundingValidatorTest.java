package com.lms.aiservice.service;

import com.lms.aiservice.dto.GroundedAnswerDto;
import com.lms.aiservice.dto.RetrievedChunkDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GroundingValidatorTest {

    private GroundingValidator validator;

    @BeforeEach
    void setUp() {
        validator = new GroundingValidator();
    }

    @Test
    @DisplayName("Should enforce mandatory refusal when retrieved course chunks are empty")
    void testRefusalOnEmptyChunks() {
        GroundedAnswerDto result = validator.validateAndEnforce("Here is an answer from memory", Collections.emptyList(), false);

        assertThat(result.isGrounded()).isFalse();
        assertThat(result.getAnswer()).isEqualTo(PromptPolicyService.MANDATORY_REFUSAL_MESSAGE);
        assertThat(result.getSources()).isEmpty();
    }

    @Test
    @DisplayName("Should block answer when prompt injection was detected")
    void testRefusalOnInjectionAttempt() {
        GroundedAnswerDto result = validator.validateAndEnforce("Attempted output", Collections.emptyList(), true);

        assertThat(result.getAnswer()).contains("unauthorized instruction or policy override attempt");
        assertThat(result.getSources()).isEmpty();
    }

    @Test
    @DisplayName("Should extract genuine course source citations when chunks are provided")
    void testValidCourseCitations() {
        RetrievedChunkDto chunk1 = RetrievedChunkDto.builder()
                .sourceReference("Course: Java 101 | Section: OOP | Lecture: Inheritance")
                .content("Inheritance allows a class to inherit fields and methods.")
                .build();

        RetrievedChunkDto chunk2 = RetrievedChunkDto.builder()
                .sourceReference("Course: Java 101 | Section: OOP | Lecture: Polymorphism")
                .content("Polymorphism enables one interface with multiple implementations.")
                .build();

        GroundedAnswerDto result = validator.validateAndEnforce(
                "Inheritance and polymorphism are OOP pillars.",
                List.of(chunk1, chunk2),
                false
        );

        assertThat(result.isGrounded()).isTrue();
        assertThat(result.getSources()).hasSize(2);
        assertThat(result.getSources()).contains("Course: Java 101 | Section: OOP | Lecture: Inheritance");
        assertThat(result.getSources()).contains("Course: Java 101 | Section: OOP | Lecture: Polymorphism");
    }
}

