package com.reviewiq.ai.dto;

import java.util.List;

public record AiReviewResponse(
        String summary,
        int score,
        List<String> findings
) {
}
