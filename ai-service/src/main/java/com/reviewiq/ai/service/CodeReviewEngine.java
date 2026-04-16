package com.reviewiq.ai.service;

import com.reviewiq.ai.dto.AiReviewResponse;

public interface CodeReviewEngine {

    AiReviewResponse analyze(String repositoryName, String language, String sourceCode);
}
