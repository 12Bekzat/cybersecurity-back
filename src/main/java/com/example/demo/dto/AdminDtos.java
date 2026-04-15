package com.example.demo.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public final class AdminDtos {

    private AdminDtos() {
    }

    public record CourseAdminRequest(
        @NotBlank @Size(max = 140) String slug,
        @NotBlank @Size(max = 180) String title,
        @NotBlank @Size(max = 220) String subtitle,
        @NotBlank @Size(max = 500) String description,
        @NotBlank String longDescription,
        @NotBlank @Size(max = 60) String level,
        @NotBlank @Size(max = 80) String category,
        @NotBlank @Size(max = 40) String accentColor,
        @NotBlank @Size(max = 60) String coverTag,
        @NotNull @Min(5) @Max(600) Integer estimatedMinutes,
        @NotNull Boolean published,
        @NotNull Boolean featured,
        @NotNull @Min(0) Integer sortOrder,
        @NotEmpty List<@Valid LessonAdminRequest> lessons,
        @NotEmpty List<@Valid QuizAdminRequest> quizzes
    ) {
    }

    public record LessonAdminRequest(
        @NotBlank @Size(max = 180) String title,
        @NotBlank @Size(max = 500) String summary,
        @NotBlank String content,
        @NotBlank @Size(max = 180) String videoTitle,
        @NotBlank @Size(max = 400) String videoUrl,
        @NotBlank @Size(max = 40) String duration,
        @NotBlank @Size(max = 40) String lessonType,
        @NotBlank String safetyChecklist,
        @NotNull @Min(1) Integer position
    ) {
    }

    public record QuizAdminRequest(
        @NotBlank @Size(max = 180) String title,
        @NotBlank @Size(max = 500) String description,
        @NotNull @Min(1) @Max(100) Integer passingScore,
        @NotNull @Min(1) Integer position,
        @NotEmpty List<@Valid QuestionAdminRequest> questions
    ) {
    }

    public record QuestionAdminRequest(
        @NotBlank @Size(max = 600) String prompt,
        @NotBlank @Size(max = 500) String explanation,
        @NotNull @Min(1) Integer position,
        @NotEmpty List<@Valid OptionAdminRequest> options
    ) {
    }

    public record OptionAdminRequest(
        @NotBlank @Size(max = 400) String text,
        @NotNull Boolean correct
    ) {
    }

    public record GameAdminRequest(
        @NotBlank @Size(max = 140) String slug,
        @NotBlank @Size(max = 180) String title,
        @NotBlank @Size(max = 500) String description,
        @NotBlank String instructions,
        @NotBlank @Size(max = 60) String gameType,
        @NotBlank @Size(max = 60) String difficulty,
        @NotBlank @Size(max = 40) String accentColor,
        @NotNull @Min(5) @Max(500) Integer rewardPoints,
        @NotNull @Min(1) @Max(120) Integer estimatedMinutes,
        @NotBlank @Size(max = 80) String thumbnailLabel,
        @NotBlank String contentJson,
        @NotNull Boolean published,
        @NotNull Boolean featured
    ) {
    }

    public record UserRoleUpdateRequest(
        @NotBlank String role
    ) {
    }

    public record AdminOverviewResponse(
        long totalUsers,
        long totalStudents,
        long totalAdmins,
        long totalCourses,
        long totalLessons,
        long totalQuizzes,
        long totalGames,
        long totalQuizAttempts
    ) {
    }

    public record AdminUserView(
        Long id,
        String username,
        String fullName,
        Integer age,
        String city,
        String gradeLevel,
        String role,
        Integer safePoints,
        Integer streakDays,
        LocalDateTime createdAt
    ) {
    }

    public record AdminCourseView(
        Long id,
        String slug,
        String title,
        String subtitle,
        String description,
        String longDescription,
        String level,
        String category,
        String accentColor,
        String coverTag,
        Integer estimatedMinutes,
        Boolean published,
        Boolean featured,
        Integer sortOrder,
        List<AdminLessonView> lessons,
        List<AdminQuizView> quizzes
    ) {
    }

    public record AdminLessonView(
        Long id,
        String title,
        String summary,
        String content,
        String videoTitle,
        String videoUrl,
        String duration,
        String lessonType,
        String safetyChecklist,
        Integer position
    ) {
    }

    public record AdminQuizView(
        Long id,
        String title,
        String description,
        Integer passingScore,
        Integer position,
        List<AdminQuestionView> questions
    ) {
    }

    public record AdminQuestionView(
        Long id,
        String prompt,
        String explanation,
        Integer position,
        List<AdminOptionView> options
    ) {
    }

    public record AdminOptionView(
        Long id,
        String text,
        Boolean correct
    ) {
    }

    public record AdminBootstrapResponse(
        AdminOverviewResponse overview,
        List<AdminUserView> users,
        List<AdminCourseView> courses,
        List<ApiDtos.GameView> games
    ) {
    }
}
