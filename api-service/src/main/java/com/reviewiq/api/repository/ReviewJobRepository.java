package com.reviewiq.api.repository;

import com.reviewiq.api.entity.ReviewJob;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewJobRepository extends JpaRepository<ReviewJob, String> {

    List<ReviewJob> findTop25ByOrderByCreatedAtDesc();
}
