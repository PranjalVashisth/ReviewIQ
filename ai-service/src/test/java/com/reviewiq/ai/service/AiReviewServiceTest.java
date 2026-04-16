package com.reviewiq.ai.service;

import com.reviewiq.ai.config.AiProperties;
import com.reviewiq.ai.dto.AiReviewRequest;
import com.reviewiq.ai.dto.AiReviewResponse;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AiReviewServiceTest {

    @Test
    void fallsBackToHeuristicWhenOpenAiIsNotConfigured() {
        HeuristicCodeReviewEngine heuristicEngine = mock(HeuristicCodeReviewEngine.class);
        OpenAiCodeReviewEngine openAiEngine = mock(OpenAiCodeReviewEngine.class);
        AiProperties properties = new AiProperties(
                "auto",
                new AiProperties.OpenAiProperties("", "gpt-4.1-mini", "https://api.openai.com/v1")
        );

        AiReviewResponse heuristicResponse = new AiReviewResponse("[Heuristic] local", 7, List.of("Add tests"));
        when(heuristicEngine.analyze(anyString(), anyString(), anyString())).thenReturn(heuristicResponse);

        AiReviewService service = new AiReviewService(properties, heuristicEngine, openAiEngine);

        AiReviewResponse result = service.review(new AiReviewRequest("demo", "java", "class Demo {}"));

        assertThat(result.summary()).isEqualTo("[Heuristic] local");
        assertThat(result.findings()).containsExactly("Add tests");
    }

    @Test
    void fallsBackToHeuristicWhenOpenAiFails() {
        HeuristicCodeReviewEngine heuristicEngine = mock(HeuristicCodeReviewEngine.class);
        OpenAiCodeReviewEngine openAiEngine = mock(OpenAiCodeReviewEngine.class);
        AiProperties properties = new AiProperties(
                "openai",
                new AiProperties.OpenAiProperties("test-key", "gpt-4.1-mini", "https://api.openai.com/v1")
        );

        when(heuristicEngine.analyze(anyString(), anyString(), anyString()))
                .thenReturn(new AiReviewResponse("[Heuristic] local", 6, List.of("Fix logging")));
        doThrow(new IllegalStateException("provider timeout")).when(openAiEngine)
                .analyze(anyString(), anyString(), anyString());

        AiReviewService service = new AiReviewService(properties, heuristicEngine, openAiEngine);

        AiReviewResponse result = service.review(new AiReviewRequest("demo", "java", "class Demo {}"));

        assertThat(result.summary()).contains("OpenAI fallback triggered: provider timeout");
        assertThat(result.score()).isEqualTo(6);
    }
}
