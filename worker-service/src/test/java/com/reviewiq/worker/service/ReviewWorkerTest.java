package com.reviewiq.worker.service;

import com.reviewiq.worker.client.AiServiceClient;
import com.reviewiq.worker.entity.ReviewJob;
import com.reviewiq.worker.entity.ReviewStatus;
import com.reviewiq.worker.repository.ReviewJobRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewWorkerTest {

    @Mock
    private ReviewJobRepository reviewJobRepository;

    @Mock
    private AiServiceClient aiServiceClient;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Test
    void completesJobWhenAiAnalysisSucceeds() throws Exception {
        ReviewWorker reviewWorker = new ReviewWorker(reviewJobRepository, aiServiceClient, rabbitTemplate, 3);
        ReviewJob job = new ReviewJob();
        setField(job, "id", "job-1");
        setField(job, "repositoryName", "reviewiq-demo");
        setField(job, "branchName", "main");
        setField(job, "language", "java");
        setField(job, "sourceCode", "class Demo {}");
        job.setStatus(ReviewStatus.QUEUED);

        when(reviewJobRepository.findById("job-1")).thenReturn(Optional.of(job));
        when(aiServiceClient.analyzeCode(any(), any(), any()))
                .thenReturn(new AiServiceClient.AiReviewResult("Looks healthy.", 8, List.of("Add unit tests")));

        reviewWorker.consume("job-1");

        assertThat(job.getStatus()).isEqualTo(ReviewStatus.COMPLETED);
        assertThat(job.getReviewSummary()).contains("Looks healthy.");
        verify(rabbitTemplate, never()).convertAndSend(anyString(), anyString(), any(Object.class));
    }

    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
