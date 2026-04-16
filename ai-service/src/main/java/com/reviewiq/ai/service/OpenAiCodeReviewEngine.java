package com.reviewiq.ai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.reviewiq.ai.config.AiProperties;
import com.reviewiq.ai.dto.AiReviewResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class OpenAiCodeReviewEngine implements CodeReviewEngine {

    private static final String REVIEW_SCHEMA_NAME = "reviewiq_code_review";
    private static final String DEFAULT_BASE_URL = "https://api.openai.com/v1";

    private final AiProperties aiProperties;
    private final ObjectMapper objectMapper;

    public OpenAiCodeReviewEngine(AiProperties aiProperties, ObjectMapper objectMapper) {
        this.aiProperties = aiProperties;
        this.objectMapper = objectMapper;
    }

    @Override
    public AiReviewResponse analyze(String repositoryName, String language, String sourceCode) {
        AiProperties.OpenAiProperties openAi = aiProperties.openai();
        RestClient client = RestClient.builder()
                .baseUrl(resolveBaseUrl(openAi))
                .defaultHeader("Authorization", "Bearer " + openAi.apiKey())
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .build();

        Map<String, Object> payload = Map.of(
                "model", openAi.model(),
                "input", buildInput(repositoryName, language, sourceCode),
                "text", Map.of(
                        "format", Map.of(
                                "type", "json_schema",
                                "name", REVIEW_SCHEMA_NAME,
                                "strict", true,
                                "schema", reviewSchema()
                        )
                )
        );

        JsonNode responseBody = client.post()
                .uri("/responses")
                .body(payload)
                .retrieve()
                .body(JsonNode.class);

        JsonNode outputText = responseBody.path("output_text");
        if (outputText.isMissingNode() || outputText.asText().isBlank()) {
            throw new IllegalStateException("OpenAI response did not include output_text.");
        }

        try {
            JsonNode parsed = objectMapper.readTree(outputText.asText());
            String summary = parsed.path("summary").asText("Review completed with OpenAI.");
            int score = parsed.path("score").asInt(7);
            List<String> findings = objectMapper.convertValue(
                    parsed.path("findings"),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, String.class)
            );

            return new AiReviewResponse(
                    "[OpenAI] " + summary,
                    score,
                    findings == null || findings.isEmpty()
                            ? List.of("No specific issues were returned. Review the summary and add tests before shipping.")
                            : findings
            );
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to parse structured response from OpenAI.", exception);
        }
    }

    private String resolveBaseUrl(AiProperties.OpenAiProperties openAi) {
        if (openAi.baseUrl() == null || openAi.baseUrl().isBlank()) {
            return DEFAULT_BASE_URL;
        }
        return openAi.baseUrl();
    }

    private List<Map<String, Object>> buildInput(String repositoryName, String language, String sourceCode) {
        return List.of(
                Map.of(
                        "role", "system",
                        "content", List.of(
                                Map.of(
                                        "type", "input_text",
                                        "text", """
You are ReviewIQ, a careful senior code reviewer.
Return JSON only.
Assess the code for correctness, maintainability, testing, reliability, and production readiness.
Keep findings concrete and practical.
Score from 1 to 10 where 10 is excellent.
Use between 1 and 5 findings.
If the code is strong, findings can focus on the most important next improvements.
"""
                                )
                        )
                ),
                Map.of(
                        "role", "user",
                        "content", List.of(
                                Map.of(
                                        "type", "input_text",
                                        "text", """
Repository: %s
Language: %s

Review this code:

%s
""".formatted(repositoryName, language, sourceCode)
                                )
                        )
                )
        );
    }

    private Map<String, Object> reviewSchema() {
        return Map.of(
                "type", "object",
                "additionalProperties", false,
                "properties", Map.of(
                        "summary", Map.of(
                                "type", "string",
                                "description", "One short summary sentence of the review."
                        ),
                        "score", Map.of(
                                "type", "integer",
                                "minimum", 1,
                                "maximum", 10,
                                "description", "Overall code quality score from 1 to 10."
                        ),
                        "findings", Map.of(
                                "type", "array",
                                "description", "Short, actionable code review findings.",
                                "items", Map.of("type", "string")
                        )
                ),
                "required", List.of("summary", "score", "findings")
        );
    }
}
