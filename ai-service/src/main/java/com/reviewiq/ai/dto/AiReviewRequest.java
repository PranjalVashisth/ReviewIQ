package com.reviewiq.ai.dto;

import jakarta.validation.constraints.NotBlank;

public record AiReviewRequest(
        @NotBlank String repositoryName,
        @NotBlank String language,
        @NotBlank String sourceCode
) {
}
