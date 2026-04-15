package com.example.demo.controller;

import com.example.demo.dto.AdminDtos;
import com.example.demo.dto.ApiDtos;
import com.example.demo.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/bootstrap")
    public AdminDtos.AdminBootstrapResponse bootstrap() {
        return adminService.getBootstrap();
    }

    @PostMapping("/courses")
    public ApiDtos.CourseView createCourse(@Valid @RequestBody AdminDtos.CourseAdminRequest request) {
        return adminService.createCourse(request);
    }

    @PutMapping("/courses/{courseId}")
    public ApiDtos.CourseView updateCourse(@PathVariable Long courseId, @Valid @RequestBody AdminDtos.CourseAdminRequest request) {
        return adminService.updateCourse(courseId, request);
    }

    @DeleteMapping("/courses/{courseId}")
    public void deleteCourse(@PathVariable Long courseId) {
        adminService.deleteCourse(courseId);
    }

    @PostMapping("/games")
    public ApiDtos.GameView createGame(@Valid @RequestBody AdminDtos.GameAdminRequest request) {
        return adminService.createGame(request);
    }

    @PutMapping("/games/{gameId}")
    public ApiDtos.GameView updateGame(@PathVariable Long gameId, @Valid @RequestBody AdminDtos.GameAdminRequest request) {
        return adminService.updateGame(gameId, request);
    }

    @DeleteMapping("/games/{gameId}")
    public void deleteGame(@PathVariable Long gameId) {
        adminService.deleteGame(gameId);
    }

    @PutMapping("/users/{userId}/role")
    public AdminDtos.AdminUserView updateRole(
        @PathVariable Long userId,
        @Valid @RequestBody AdminDtos.UserRoleUpdateRequest request
    ) {
        return adminService.updateUserRole(userId, request);
    }

    @DeleteMapping("/users/{userId}")
    public void deleteUser(@PathVariable Long userId) {
        adminService.deleteUser(userId);
    }
}
