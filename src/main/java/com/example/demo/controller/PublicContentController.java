package com.example.demo.controller;

import com.example.demo.dto.ApiDtos;
import com.example.demo.service.ContentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public")
public class PublicContentController {

    private final ContentService contentService;

    public PublicContentController(ContentService contentService) {
        this.contentService = contentService;
    }

    @GetMapping("/courses/cards")
    public List<ApiDtos.CourseCard> courseCards() {
        return contentService.getPublicCourseCards();
    }

    @GetMapping("/courses")
    public List<ApiDtos.CourseView> courses() {
        return contentService.getPublicCourses();
    }

    @GetMapping("/courses/{courseId}")
    public ApiDtos.CourseView course(@PathVariable Long courseId) {
        return contentService.getPublicCourse(courseId);
    }

    @GetMapping("/games")
    public List<ApiDtos.GameView> games() {
        return contentService.getPublicGames();
    }
}
