package com.example.demo.repository;

import com.example.demo.domain.LessonCompletion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LessonCompletionRepository extends JpaRepository<LessonCompletion, Long> {
    boolean existsByUserIdAndLessonId(Long userId, Long lessonId);
    long countByUserIdAndLessonCourseId(Long userId, Long courseId);
    List<LessonCompletion> findAllByUserId(Long userId);
}
