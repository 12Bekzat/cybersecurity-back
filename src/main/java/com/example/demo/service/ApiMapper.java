package com.example.demo.service;

import com.example.demo.domain.AppUser;
import com.example.demo.domain.Course;
import com.example.demo.domain.Game;
import com.example.demo.domain.GameProgress;
import com.example.demo.domain.Lesson;
import com.example.demo.domain.Quiz;
import com.example.demo.domain.QuizAttempt;
import com.example.demo.domain.QuizOption;
import com.example.demo.domain.QuizQuestion;
import com.example.demo.dto.AdminDtos;
import com.example.demo.dto.ApiDtos;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class ApiMapper {

    public ApiDtos.UserSummary toUserSummary(AppUser user) {
        return new ApiDtos.UserSummary(
            user.getId(),
            user.getUsername(),
            user.getFullName(),
            user.getAge(),
            user.getCity(),
            user.getGradeLevel(),
            user.getRole().name(),
            user.getSafePoints(),
            user.getStreakDays()
        );
    }

    public AdminDtos.AdminUserView toAdminUserView(AppUser user) {
        return new AdminDtos.AdminUserView(
            user.getId(),
            user.getUsername(),
            user.getFullName(),
            user.getAge(),
            user.getCity(),
            user.getGradeLevel(),
            user.getRole().name(),
            user.getSafePoints(),
            user.getStreakDays(),
            user.getCreatedAt()
        );
    }

    public AdminDtos.AdminCourseView toAdminCourseView(Course course) {
        List<AdminDtos.AdminLessonView> lessons = course.getLessons().stream()
            .map(this::toAdminLessonView)
            .toList();

        List<AdminDtos.AdminQuizView> quizzes = course.getQuizzes().stream()
            .map(this::toAdminQuizView)
            .toList();

        return new AdminDtos.AdminCourseView(
            course.getId(),
            course.getSlug(),
            course.getTitle(),
            course.getSubtitle(),
            course.getDescription(),
            course.getLongDescription(),
            course.getLevel(),
            course.getCategory(),
            course.getAccentColor(),
            course.getCoverTag(),
            course.getEstimatedMinutes(),
            course.getPublished(),
            course.getFeatured(),
            course.getSortOrder(),
            lessons,
            quizzes
        );
    }

    public ApiDtos.CourseCard toCourseCard(Course course, int progressPercent) {
        return new ApiDtos.CourseCard(
            course.getId(),
            course.getSlug(),
            course.getTitle(),
            course.getSubtitle(),
            course.getDescription(),
            course.getLevel(),
            course.getCategory(),
            course.getAccentColor(),
            course.getCoverTag(),
            course.getEstimatedMinutes(),
            course.getLessons().size(),
            course.getQuizzes().size(),
            progressPercent,
            course.getFeatured()
        );
    }

    public ApiDtos.CourseView toCourseView(
        Course course,
        int progressPercent,
        Set<Long> completedLessonIds,
        Map<Long, QuizAttempt> bestAttempts
    ) {
        List<ApiDtos.LessonView> lessons = course.getLessons().stream()
            .map(lesson -> toLessonView(lesson, completedLessonIds.contains(lesson.getId())))
            .toList();

        List<ApiDtos.QuizView> quizzes = course.getQuizzes().stream()
            .map(quiz -> toQuizView(quiz, bestAttempts.get(quiz.getId())))
            .toList();

        return new ApiDtos.CourseView(
            course.getId(),
            course.getSlug(),
            course.getTitle(),
            course.getSubtitle(),
            course.getDescription(),
            course.getLongDescription(),
            course.getLevel(),
            course.getCategory(),
            course.getAccentColor(),
            course.getCoverTag(),
            course.getEstimatedMinutes(),
            progressPercent,
            course.getFeatured(),
            lessons,
            quizzes
        );
    }

    public ApiDtos.LessonView toLessonView(Lesson lesson, boolean completed) {
        return new ApiDtos.LessonView(
            lesson.getId(),
            lesson.getTitle(),
            lesson.getSummary(),
            lesson.getContent(),
            lesson.getVideoTitle(),
            lesson.getVideoUrl(),
            lesson.getDuration(),
            lesson.getLessonType(),
            lesson.getSafetyChecklist(),
            lesson.getPosition(),
            completed
        );
    }

    public AdminDtos.AdminLessonView toAdminLessonView(Lesson lesson) {
        return new AdminDtos.AdminLessonView(
            lesson.getId(),
            lesson.getTitle(),
            lesson.getSummary(),
            lesson.getContent(),
            lesson.getVideoTitle(),
            lesson.getVideoUrl(),
            lesson.getDuration(),
            lesson.getLessonType(),
            lesson.getSafetyChecklist(),
            lesson.getPosition()
        );
    }

    public ApiDtos.QuizView toQuizView(Quiz quiz, QuizAttempt latestAttempt) {
        List<ApiDtos.QuizQuestionView> questions = quiz.getQuestions().stream()
            .map(this::toQuizQuestionView)
            .toList();

        Integer latestScore = latestAttempt != null ? latestAttempt.getScore() : null;
        Boolean passed = latestAttempt != null ? latestAttempt.getPassed() : Boolean.FALSE;

        return new ApiDtos.QuizView(
            quiz.getId(),
            quiz.getTitle(),
            quiz.getDescription(),
            quiz.getPassingScore(),
            quiz.getPosition(),
            questions,
            latestScore,
            passed
        );
    }

    public AdminDtos.AdminQuizView toAdminQuizView(Quiz quiz) {
        List<AdminDtos.AdminQuestionView> questions = quiz.getQuestions().stream()
            .map(this::toAdminQuestionView)
            .toList();

        return new AdminDtos.AdminQuizView(
            quiz.getId(),
            quiz.getTitle(),
            quiz.getDescription(),
            quiz.getPassingScore(),
            quiz.getPosition(),
            questions
        );
    }

    public ApiDtos.QuizQuestionView toQuizQuestionView(QuizQuestion question) {
        List<ApiDtos.QuizOptionView> options = question.getOptions().stream()
            .map(this::toQuizOptionView)
            .toList();
        return new ApiDtos.QuizQuestionView(
            question.getId(),
            question.getPrompt(),
            question.getExplanation(),
            question.getPosition(),
            options
        );
    }

    public AdminDtos.AdminQuestionView toAdminQuestionView(QuizQuestion question) {
        List<AdminDtos.AdminOptionView> options = question.getOptions().stream()
            .map(this::toAdminOptionView)
            .toList();

        return new AdminDtos.AdminQuestionView(
            question.getId(),
            question.getPrompt(),
            question.getExplanation(),
            question.getPosition(),
            options
        );
    }

    public ApiDtos.QuizOptionView toQuizOptionView(QuizOption option) {
        return new ApiDtos.QuizOptionView(option.getId(), option.getText());
    }

    public AdminDtos.AdminOptionView toAdminOptionView(QuizOption option) {
        return new AdminDtos.AdminOptionView(option.getId(), option.getText(), option.getCorrect());
    }

    public ApiDtos.GameView toGameView(Game game, GameProgress progress) {
        Integer bestScore = progress != null ? progress.getBestScore() : 0;
        Boolean completed = progress != null && progress.getCompleted();
        return new ApiDtos.GameView(
            game.getId(),
            game.getSlug(),
            game.getTitle(),
            game.getDescription(),
            game.getInstructions(),
            game.getGameType(),
            game.getDifficulty(),
            game.getAccentColor(),
            game.getRewardPoints(),
            game.getEstimatedMinutes(),
            game.getThumbnailLabel(),
            game.getContentJson(),
            game.getPublished(),
            game.getFeatured(),
            bestScore,
            completed
        );
    }
}
