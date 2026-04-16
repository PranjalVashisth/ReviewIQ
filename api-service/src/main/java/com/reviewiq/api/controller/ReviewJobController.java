package com.reviewiq.api.controller;

import com.reviewiq.api.dto.CreateReviewRequest;
import com.reviewiq.api.dto.ReviewJobResponse;
import com.reviewiq.api.service.ReviewJobService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/v1/reviews")
public class ReviewJobController {

    private final ReviewJobService reviewJobService;

    public ReviewJobController(ReviewJobService reviewJobService) {
        this.reviewJobService = reviewJobService;
    }

    @GetMapping
    public List<ReviewJobResponse> listReviews() {
        return reviewJobService.listRecentReviews();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ReviewJobResponse createReview(@Valid @RequestBody CreateReviewRequest request) {
        return reviewJobService.createReview(request);
    }

    @GetMapping("/{id}")
    public ReviewJobResponse getReview(@PathVariable("id") String id) {
        return reviewJobService.getReview(id);
    }

    @PostMapping("/{id}/retry")
    public ReviewJobResponse retryReview(@PathVariable("id") String id) {
        return reviewJobService.retryReview(id);
    }
}
