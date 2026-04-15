package com.example.demo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class ApiDtos {

    private ApiDtos() {
    }

    public record AuthRequest(
        @NotBlank String username,
        @NotBlank String password
    ) {
    }

    public record RegisterRequest(
        @NotBlank @Size(min = 3, max = 50) String username,
        @NotBlank @Size(min = 6, max = 120) String password,
        @NotBlank @Size(max = 160) String fullName,
        @NotNull @Min(6) @Max(18) Integer age,
        @NotBlank @Size(max = 120) String city,
        @NotBlank @Size(max = 60) String gradeLevel
    ) {
    }

    public record UserSummary(
        Long id,
        String username,
        String fullName,
        Integer age,
        String city,
        String gradeLevel,
        String role,
        Integer safePoints,
        Integer streakDays
    ) {
    }

    public record AuthResponse(
        String token,
        UserSummary user
    ) {
    }

    public record CourseCard(
        Long id,
        String slug,
        String title,
        String subtitle,
        String description,
        String level,
        String category,
        String accentColor,
        String coverTag,
        Integer estimatedMinutes,
        Integer lessonCount,
        Integer quizCount,
        Integer progressPercent,
        Boolean featured
    ) {
    }

    public record LessonView(
        Long id,
        String title,
        String summary,
        String content,
        String videoTitle,
        String videoUrl,
        String duration,
        String lessonType,
        String safetyChecklist,
        Integer position,
        Boolean completed
    ) {
    }

    public record QuizOptionView(
        Long id,
        String text
    ) {
    }

    public record QuizQuestionView(
        Long id,
        String prompt,
        String explanation,
        Integer position,
        List<QuizOptionView> options
    ) {
    }

    public record QuizView(
        Long id,
        String title,
        String description,
        Integer passingScore,
        Integer position,
        List<QuizQuestionView> questions,
        Integer latestScore,
        Boolean passed
    ) {
    }

    public record CourseView(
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
        Integer progressPercent,
        Boolean featured,
        List<LessonView> lessons,
        List<QuizView> quizzes
    ) {
    }

    public record GameView(
        Long id,
        String slug,
        String title,
        String description,
        String instructions,
        String gameType,
        String difficulty,
        String accentColor,
        Integer rewardPoints,
        Integer estimatedMinutes,
        String thumbnailLabel,
        String contentJson,
        Boolean published,
        Boolean featured,
        Integer bestScore,
        Boolean completed
    ) {
    }

    public record AchievementCard(
        String title,
        String description,
        String theme
    ) {
    }

    public record DashboardResponse(
        UserSummary user,
        List<CourseCard> featuredCourses,
        List<CourseCard> myCourses,
        List<GameView> games,
        List<AchievementCard> achievements
    ) {
    }

    public record QuizSubmissionRequest(
        @NotEmpty List<Long> selectedOptionIds
    ) {
    }

    public record QuestionEvaluation(
        Long questionId,
        String prompt,
        String explanation,
        String correctOption,
        String selectedOption,
        Boolean correct
    ) {
    }

    public record QuizSubmissionResponse(
        Integer score,
        Integer maxScore,
        Boolean passed,
        Integer earnedPoints,
        Integer courseProgressPercent,
        List<QuestionEvaluation> evaluations
    ) {
    }

    public record ActionResponse(
        String message,
        Integer earnedPoints,
        Integer progressPercent
    ) {
    }

    public record GameCompletionRequest(
        @NotNull @Min(0) @Max(100) Integer score
    ) {
    }

    public record GameCompletionResponse(
        String message,
        Integer earnedPoints,
        Integer bestScore,
        Boolean completed
    ) {
    }
}
