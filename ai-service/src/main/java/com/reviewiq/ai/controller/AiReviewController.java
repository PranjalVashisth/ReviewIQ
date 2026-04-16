package com.reviewiq.ai.controller;

import com.reviewiq.ai.dto.AiReviewRequest;
import com.reviewiq.ai.dto.AiReviewResponse;
import com.reviewiq.ai.service.AiReviewService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/reviews")
public class AiReviewController {

    private final AiReviewService aiReviewService;

    public AiReviewController(AiReviewService aiReviewService) {
        this.aiReviewService = aiReviewService;
    }

    @PostMapping("/analyze")
    public AiReviewResponse analyze(@Valid @RequestBody AiReviewRequest request) {
        return aiReviewService.review(request);
    }
}
