package com.reviewiq.ai.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class HeuristicCodeReviewEngineTest {

    private final HeuristicCodeReviewEngine engine = new HeuristicCodeReviewEngine();

    @Test
    void flagsCommonCodeSmells() {
        var response = engine.analyze(
                "reviewiq-demo",
                "java",
                """
                public class Demo {
                    public void run() {
                        System.out.println("debug");
                        // TODO remove
                    }
                }
                """
        );

        assertThat(response.findings()).isNotEmpty();
        assertThat(response.score()).isLessThan(9);
    }
}
