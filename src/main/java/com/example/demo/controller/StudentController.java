package com.example.demo.controller;

import com.example.demo.domain.AppUser;
import com.example.demo.dto.ApiDtos;
import com.example.demo.service.ContentService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final ContentService contentService;

    public StudentController(ContentService contentService) {
        this.contentService = contentService;
    }

    @GetMapping("/dashboard")
    public ApiDtos.DashboardResponse dashboard(@AuthenticationPrincipal AppUser user) {
        return contentService.getDashboard(user);
    }

    @GetMapping("/courses")
    public List<ApiDtos.CourseView> courses(@AuthenticationPrincipal AppUser user) {
        return contentService.getStudentCourses(user);
    }

    @GetMapping("/courses/{courseId}")
    public ApiDtos.CourseView course(@AuthenticationPrincipal AppUser user, @PathVariable Long courseId) {
        return contentService.getStudentCourse(user, courseId);
    }

    @GetMapping("/games")
    public List<ApiDtos.GameView> games(@AuthenticationPrincipal AppUser user) {
        return contentService.getStudentGames(user);
    }

    @PostMapping("/courses/{courseId}/enroll")
    public ApiDtos.ActionResponse enroll(@AuthenticationPrincipal AppUser user, @PathVariable Long courseId) {
        return contentService.enroll(user, courseId);
    }

    @PostMapping("/lessons/{lessonId}/complete")
    public ApiDtos.ActionResponse completeLesson(@AuthenticationPrincipal AppUser user, @PathVariable Long lessonId) {
        return contentService.completeLesson(user, lessonId);
    }

    @PostMapping("/quizzes/{quizId}/submit")
    public ApiDtos.QuizSubmissionResponse submitQuiz(
        @AuthenticationPrincipal AppUser user,
        @PathVariable Long quizId,
        @Valid @RequestBody ApiDtos.QuizSubmissionRequest request
    ) {
        return contentService.submitQuiz(user, quizId, request);
    }

    @PostMapping("/games/{gameId}/complete")
    public ApiDtos.GameCompletionResponse completeGame(
        @AuthenticationPrincipal AppUser user,
        @PathVariable Long gameId,
        @Valid @RequestBody ApiDtos.GameCompletionRequest request
    ) {
        return contentService.completeGame(user, gameId, request);
    }
}
