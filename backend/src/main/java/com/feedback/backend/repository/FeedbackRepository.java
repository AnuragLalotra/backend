package com.feedback.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.feedback.backend.model.Feedback;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
}