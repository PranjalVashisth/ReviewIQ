package com.reviewiq.api.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateReviewRequest(
        @NotBlank String repositoryName,
        @NotBlank String branchName,
        @NotBlank String language,
        @NotBlank String sourceCode
) {
}
