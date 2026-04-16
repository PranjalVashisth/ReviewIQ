package com.reviewiq.ai.service;

import com.reviewiq.ai.dto.AiReviewResponse;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class HeuristicCodeReviewEngine implements CodeReviewEngine {

    @Override
    public AiReviewResponse analyze(String repositoryName, String language, String sourceCode) {
        List<String> findings = new ArrayList<>();
        String normalized = sourceCode.toLowerCase();
        int score = 9;

        if (normalized.contains("system.out.println")) {
            findings.add("Replace console logging with structured application logging.");
            score--;
        }
        if (normalized.contains("todo")) {
            findings.add("Resolve TODO markers before production rollout.");
            score--;
        }
        if (normalized.contains("catch (exception") || normalized.contains("catch(exception")) {
            findings.add("Avoid catching generic Exception; handle expected failure modes explicitly.");
            score -= 2;
        }
        if (!normalized.contains("test") && !normalized.contains("@test")) {
            findings.add("Add tests that cover the critical execution path for this change.");
            score--;
        }
        if (normalized.contains("thread.sleep")) {
            findings.add("Avoid blocking sleeps in production paths; prefer scheduling or backoff utilities.");
            score--;
        }

        if (findings.isEmpty()) {
            findings.add("The submission looks structurally clean; focus next on maintainability and tests.");
        }

        score = Math.max(score, 1);
        String summary = "[Heuristic] ReviewIQ analyzed " + repositoryName + " (" + language + ") and found "
                + findings.size() + " improvement area(s).";

        return new AiReviewResponse(summary, score, findings);
    }
}
