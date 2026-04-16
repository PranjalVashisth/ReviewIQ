package com.reviewiq.worker.repository;

import com.reviewiq.worker.entity.ReviewJob;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewJobRepository extends JpaRepository<ReviewJob, String> {
}
