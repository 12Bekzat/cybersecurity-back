package com.example.demo.service;

import com.example.demo.domain.AppUser;
import com.example.demo.domain.Course;
import com.example.demo.domain.Game;
import com.example.demo.domain.Lesson;
import com.example.demo.domain.Quiz;
import com.example.demo.domain.QuizOption;
import com.example.demo.domain.QuizQuestion;
import com.example.demo.domain.UserRole;
import com.example.demo.dto.AdminDtos;
import com.example.demo.dto.ApiDtos;
import com.example.demo.repository.AppUserRepository;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.GameRepository;
import com.example.demo.repository.LessonRepository;
import com.example.demo.repository.QuizAttemptRepository;
import com.example.demo.repository.QuizRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class AdminService {

    private final AppUserRepository userRepository;
    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;
    private final QuizRepository quizRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final GameRepository gameRepository;
    private final ApiMapper apiMapper;

    public AdminService(
        AppUserRepository userRepository,
        CourseRepository courseRepository,
        LessonRepository lessonRepository,
        QuizRepository quizRepository,
        QuizAttemptRepository quizAttemptRepository,
        GameRepository gameRepository,
        ApiMapper apiMapper
    ) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.lessonRepository = lessonRepository;
        this.quizRepository = quizRepository;
        this.quizAttemptRepository = quizAttemptRepository;
        this.gameRepository = gameRepository;
        this.apiMapper = apiMapper;
    }

    @Transactional(readOnly = true)
    public AdminDtos.AdminBootstrapResponse getBootstrap() {
        List<AdminDtos.AdminUserView> users = userRepository.findAllByOrderByCreatedAtDesc().stream()
            .map(apiMapper::toAdminUserView)
            .toList();

        List<AdminDtos.AdminCourseView> courses = courseRepository.findAllByOrderBySortOrderAsc().stream()
            .map(apiMapper::toAdminCourseView)
            .toList();

        List<ApiDtos.GameView> games = gameRepository.findAllByOrderByFeaturedDescTitleAsc().stream()
            .map(game -> apiMapper.toGameView(game, null))
            .toList();

        return new AdminDtos.AdminBootstrapResponse(buildOverview(), users, courses, games);
    }

    @Transactional(readOnly = true)
    public AdminDtos.AdminOverviewResponse buildOverview() {
        return new AdminDtos.AdminOverviewResponse(
            userRepository.count(),
            userRepository.countByRole(UserRole.STUDENT),
            userRepository.countByRole(UserRole.ADMIN),
            courseRepository.count(),
            lessonRepository.count(),
            quizRepository.count(),
            gameRepository.count(),
            quizAttemptRepository.count()
        );
    }

    @Transactional
    public ApiDtos.CourseView createCourse(AdminDtos.CourseAdminRequest request) {
        Course course = new Course();
        applyCourseRequest(course, request);
        return apiMapper.toCourseView(courseRepository.save(course), 0, Set.of(), Map.of());
    }

    @Transactional
    public ApiDtos.CourseView updateCourse(Long courseId, AdminDtos.CourseAdminRequest request) {
        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
        applyCourseRequest(course, request);
        return apiMapper.toCourseView(courseRepository.save(course), 0, Set.of(), Map.of());
    }

    @Transactional
    public void deleteCourse(Long courseId) {
        if (!courseRepository.existsById(courseId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found");
        }
        courseRepository.deleteById(courseId);
    }

    @Transactional
    public ApiDtos.GameView createGame(AdminDtos.GameAdminRequest request) {
        Game game = new Game();
        applyGameRequest(game, request);
        return apiMapper.toGameView(gameRepository.save(game), null);
    }

    @Transactional
    public ApiDtos.GameView updateGame(Long gameId, AdminDtos.GameAdminRequest request) {
        Game game = gameRepository.findById(gameId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Game not found"));
        applyGameRequest(game, request);
        return apiMapper.toGameView(gameRepository.save(game), null);
    }

    @Transactional
    public void deleteGame(Long gameId) {
        if (!gameRepository.existsById(gameId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game not found");
        }
        gameRepository.deleteById(gameId);
    }

    @Transactional
    public AdminDtos.AdminUserView updateUserRole(Long userId, AdminDtos.UserRoleUpdateRequest request) {
        AppUser user = userRepository.findById(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        UserRole newRole = parseRole(request.role());

        if (user.getRole() == UserRole.ADMIN && newRole != UserRole.ADMIN && userRepository.countByRole(UserRole.ADMIN) <= 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one admin must remain");
        }

        user.setRole(newRole);
        return apiMapper.toAdminUserView(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(Long userId) {
        AppUser user = userRepository.findById(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (user.getRole() == UserRole.ADMIN && userRepository.countByRole(UserRole.ADMIN) <= 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot delete the last admin");
        }
        if ("admin".equalsIgnoreCase(user.getUsername())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Seed admin account cannot be deleted");
        }

        userRepository.delete(user);
    }

    private void applyCourseRequest(Course course, AdminDtos.CourseAdminRequest request) {
        String slug = normalizeSlug(request.slug());
        courseRepository.findBySlug(slug)
            .filter(existing -> !existing.getId().equals(course.getId()))
            .ifPresent(existing -> {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Course slug already exists");
            });

        course.setSlug(slug);
        course.setTitle(request.title().trim());
        course.setSubtitle(request.subtitle().trim());
        course.setDescription(request.description().trim());
        course.setLongDescription(request.longDescription().trim());
        course.setLevel(request.level().trim());
        course.setCategory(request.category().trim());
        course.setAccentColor(request.accentColor().trim());
        course.setCoverTag(request.coverTag().trim());
        course.setEstimatedMinutes(request.estimatedMinutes());
        course.setPublished(request.published());
        course.setFeatured(request.featured());
        course.setSortOrder(request.sortOrder());

        List<Lesson> lessons = request.lessons().stream()
            .map(this::toLesson)
            .toList();
        course.setLessons(lessons);

        List<Quiz> quizzes = request.quizzes().stream()
            .map(this::toQuiz)
            .toList();
        course.setQuizzes(quizzes);
    }

    private Lesson toLesson(AdminDtos.LessonAdminRequest request) {
        Lesson lesson = new Lesson();
        lesson.setTitle(request.title().trim());
        lesson.setSummary(request.summary().trim());
        lesson.setContent(request.content().trim());
        lesson.setVideoTitle(request.videoTitle().trim());
        lesson.setVideoUrl(request.videoUrl().trim());
        lesson.setDuration(request.duration().trim());
        lesson.setLessonType(request.lessonType().trim());
        lesson.setSafetyChecklist(request.safetyChecklist().trim());
        lesson.setPosition(request.position());
        return lesson;
    }

    private Quiz toQuiz(AdminDtos.QuizAdminRequest request) {
        Quiz quiz = new Quiz();
        quiz.setTitle(request.title().trim());
        quiz.setDescription(request.description().trim());
        quiz.setPassingScore(request.passingScore());
        quiz.setPosition(request.position());

        List<QuizQuestion> questions = request.questions().stream()
            .map(this::toQuestion)
            .toList();
        quiz.setQuestions(questions);
        return quiz;
    }

    private QuizQuestion toQuestion(AdminDtos.QuestionAdminRequest request) {
        long correctCount = request.options().stream().filter(AdminDtos.OptionAdminRequest::correct).count();
        if (correctCount != 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Each question must have exactly one correct option");
        }

        QuizQuestion question = new QuizQuestion();
        question.setPrompt(request.prompt().trim());
        question.setExplanation(request.explanation().trim());
        question.setPosition(request.position());

        List<QuizOption> options = request.options().stream()
            .map(this::toOption)
            .toList();
        question.setOptions(options);
        return question;
    }

    private QuizOption toOption(AdminDtos.OptionAdminRequest request) {
        QuizOption option = new QuizOption();
        option.setText(request.text().trim());
        option.setCorrect(request.correct());
        return option;
    }

    private void applyGameRequest(Game game, AdminDtos.GameAdminRequest request) {
        String slug = normalizeSlug(request.slug());
        gameRepository.findBySlug(slug)
            .filter(existing -> !existing.getId().equals(game.getId()))
            .ifPresent(existing -> {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Game slug already exists");
            });

        game.setSlug(slug);
        game.setTitle(request.title().trim());
        game.setDescription(request.description().trim());
        game.setInstructions(request.instructions().trim());
        game.setGameType(request.gameType().trim());
        game.setDifficulty(request.difficulty().trim());
        game.setAccentColor(request.accentColor().trim());
        game.setRewardPoints(request.rewardPoints());
        game.setEstimatedMinutes(request.estimatedMinutes());
        game.setThumbnailLabel(request.thumbnailLabel().trim());
        game.setContentJson(request.contentJson().trim());
        game.setPublished(request.published());
        game.setFeatured(request.featured());
    }

    private UserRole parseRole(String role) {
        try {
            return UserRole.valueOf(role.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown role: " + role);
        }
    }

    private String normalizeSlug(String value) {
        return value.trim().toLowerCase().replaceAll("[^a-z0-9-]+", "-");
    }
}
