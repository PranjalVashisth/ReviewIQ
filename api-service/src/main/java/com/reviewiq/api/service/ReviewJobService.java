package com.reviewiq.api.service;

import com.reviewiq.api.config.RabbitConfig;
import com.reviewiq.api.dto.CreateReviewRequest;
import com.reviewiq.api.dto.ReviewJobResponse;
import com.reviewiq.api.entity.ReviewJob;
import com.reviewiq.api.entity.ReviewStatus;
import com.reviewiq.api.repository.ReviewJobRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ReviewJobService {

    private final ReviewJobRepository reviewJobRepository;
    private final RabbitTemplate rabbitTemplate;

    public ReviewJobService(ReviewJobRepository reviewJobRepository, RabbitTemplate rabbitTemplate) {
        this.reviewJobRepository = reviewJobRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Transactional
    public ReviewJobResponse createReview(CreateReviewRequest request) {
        ReviewJob job = new ReviewJob();
        job.setRepositoryName(request.repositoryName());
        job.setBranchName(request.branchName());
        job.setLanguage(request.language());
        job.setSourceCode(request.sourceCode());
        job.setStatus(ReviewStatus.QUEUED);
        job.setAttempts(0);

        ReviewJob saved = reviewJobRepository.save(job);
        rabbitTemplate.convertAndSend(
                RabbitConfig.REVIEW_EXCHANGE,
                RabbitConfig.REVIEW_ROUTING_KEY,
                saved.getId()
        );

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ReviewJobResponse> listRecentReviews() {
        return reviewJobRepository.findTop25ByOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReviewJobResponse getReview(String id) {
        return reviewJobRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review job not found"));
    }

    @Transactional
    public ReviewJobResponse retryReview(String id) {
        ReviewJob job = reviewJobRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review job not found"));

        if (job.getStatus() != ReviewStatus.FAILED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only failed jobs can be retried");
        }

        job.setStatus(ReviewStatus.QUEUED);
        job.setFailureReason(null);
        job.setReviewSummary(null);
        ReviewJob saved = reviewJobRepository.save(job);

        rabbitTemplate.convertAndSend(
                RabbitConfig.REVIEW_EXCHANGE,
                RabbitConfig.REVIEW_ROUTING_KEY,
                saved.getId()
        );

        return toResponse(saved);
    }

    private ReviewJobResponse toResponse(ReviewJob job) {
        return new ReviewJobResponse(
                job.getId(),
                job.getRepositoryName(),
                job.getBranchName(),
                job.getLanguage(),
                job.getStatus(),
                job.getReviewSummary(),
                job.getFailureReason(),
                job.getAttempts(),
                job.getCreatedAt(),
                job.getUpdatedAt()
        );
    }
}
