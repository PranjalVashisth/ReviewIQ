package com.reviewiq.api.service;

import com.reviewiq.api.dto.CreateReviewRequest;
import com.reviewiq.api.entity.ReviewJob;
import com.reviewiq.api.entity.ReviewStatus;
import com.reviewiq.api.repository.ReviewJobRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewJobServiceTest {

    @Mock
    private ReviewJobRepository reviewJobRepository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private ReviewJobService reviewJobService;

    @Test
    void createReviewQueuesANewJob() {
        when(reviewJobRepository.save(any(ReviewJob.class))).thenAnswer(invocation -> {
            ReviewJob job = invocation.getArgument(0);
            setField(job, "id", "job-1");
            return job;
        });

        var response = reviewJobService.createReview(new CreateReviewRequest(
                "reviewiq-demo",
                "main",
                "java",
                "class Demo {}"
        ));

        ArgumentCaptor<ReviewJob> captor = ArgumentCaptor.forClass(ReviewJob.class);
        verify(reviewJobRepository).save(captor.capture());
        verify(rabbitTemplate).convertAndSend(anyString(), anyString(), any(Object.class));

        assertThat(captor.getValue().getStatus()).isEqualTo(ReviewStatus.QUEUED);
        assertThat(response.repositoryName()).isEqualTo("reviewiq-demo");
        assertThat(response.status()).isEqualTo(ReviewStatus.QUEUED);
    }

    private static void setField(Object target, String fieldName, Object value) throws Exception {
        var field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
