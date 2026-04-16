package com.reviewiq.api.dto;

import com.reviewiq.api.entity.ReviewStatus;

import java.time.OffsetDateTime;

public record ReviewJobResponse(
        String id,
        String repositoryName,
        String branchName,
        String language,
        ReviewStatus status,
        String reviewSummary,
        String failureReason,
        int attempts,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
