package com.reviewiq.ai.service;

import com.reviewiq.ai.config.AiProperties;
import com.reviewiq.ai.dto.AiReviewRequest;
import com.reviewiq.ai.dto.AiReviewResponse;
import org.springframework.stereotype.Service;

@Service
public class AiReviewService {

    private final AiProperties aiProperties;
    private final HeuristicCodeReviewEngine heuristicCodeReviewEngine;
    private final OpenAiCodeReviewEngine openAiCodeReviewEngine;

    public AiReviewService(
            AiProperties aiProperties,
            HeuristicCodeReviewEngine heuristicCodeReviewEngine,
            OpenAiCodeReviewEngine openAiCodeReviewEngine
    ) {
        this.aiProperties = aiProperties;
        this.heuristicCodeReviewEngine = heuristicCodeReviewEngine;
        this.openAiCodeReviewEngine = openAiCodeReviewEngine;
    }

    public AiReviewResponse review(AiReviewRequest request) {
        if (aiProperties.usesOpenAi() && aiProperties.openAiConfigured()) {
            try {
                return openAiCodeReviewEngine.analyze(
                        request.repositoryName(),
                        request.language(),
                        request.sourceCode()
                );
            } catch (Exception exception) {
                return heuristicFallback(request, exception.getMessage());
            }
        }

        return heuristicCodeReviewEngine.analyze(
                request.repositoryName(),
                request.language(),
                request.sourceCode()
        );
    }

    private AiReviewResponse heuristicFallback(AiReviewRequest request, String reason) {
        AiReviewResponse fallback = heuristicCodeReviewEngine.analyze(
                request.repositoryName(),
                request.language(),
                request.sourceCode()
        );

        return new AiReviewResponse(
                fallback.summary() + " OpenAI fallback triggered: " + sanitizeReason(reason),
                fallback.score(),
                fallback.findings()
        );
    }

    private String sanitizeReason(String reason) {
        if (reason == null || reason.isBlank()) {
            return "provider unavailable.";
        }
        return reason.replace('\n', ' ').trim();
    }
}
