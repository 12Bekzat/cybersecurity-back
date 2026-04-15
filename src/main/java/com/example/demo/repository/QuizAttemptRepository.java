package com.example.demo.repository;

import com.example.demo.domain.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    List<QuizAttempt> findAllByUserId(Long userId);
    Optional<QuizAttempt> findTopByUserIdAndQuizIdOrderBySubmittedAtDesc(Long userId, Long quizId);
    Optional<QuizAttempt> findTopByUserIdAndQuizIdOrderByScoreDescSubmittedAtDesc(Long userId, Long quizId);
    long countByUserIdAndPassedTrue(Long userId);
}
