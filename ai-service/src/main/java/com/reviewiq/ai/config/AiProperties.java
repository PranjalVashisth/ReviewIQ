package com.reviewiq.ai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "reviewiq.ai")
public record AiProperties(
        String provider,
        OpenAiProperties openai
) {

    public boolean usesOpenAi() {
        return "openai".equalsIgnoreCase(provider) || "auto".equalsIgnoreCase(provider);
    }

    public boolean openAiConfigured() {
        return openai != null && openai.apiKey() != null && !openai.apiKey().isBlank();
    }

    public record OpenAiProperties(
            String apiKey,
            String model,
            String baseUrl
    ) {
    }
}
