package com.example.demo.repository;

import com.example.demo.domain.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findAllByPublishedTrueOrderBySortOrderAsc();
    List<Course> findAllByOrderBySortOrderAsc();
    Optional<Course> findBySlug(String slug);
}
