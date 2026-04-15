package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.domain.AppUser;
import com.example.demo.domain.Course;
import com.example.demo.domain.Enrollment;
import com.example.demo.domain.Game;
import com.example.demo.domain.GameProgress;
import com.example.demo.domain.Lesson;
import com.example.demo.domain.LessonCompletion;
import com.example.demo.domain.Quiz;
import com.example.demo.domain.QuizAttempt;
import com.example.demo.domain.QuizOption;
import com.example.demo.domain.QuizQuestion;
import com.example.demo.dto.ApiDtos;
import com.example.demo.repository.AppUserRepository;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.EnrollmentRepository;
import com.example.demo.repository.GameProgressRepository;
import com.example.demo.repository.GameRepository;
import com.example.demo.repository.LessonCompletionRepository;
import com.example.demo.repository.LessonRepository;
import com.example.demo.repository.QuizAttemptRepository;
import com.example.demo.repository.QuizRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class ContentService {

    private final AppUserRepository userRepository;
    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;
    private final QuizRepository quizRepository;
    private final GameRepository gameRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final LessonCompletionRepository lessonCompletionRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final GameProgressRepository gameProgressRepository;
    private final ApiMapper apiMapper;
    private final ObjectMapper objectMapper;

    public ContentService(
        AppUserRepository userRepository,
        CourseRepository courseRepository,
        LessonRepository lessonRepository,
        QuizRepository quizRepository,
        GameRepository gameRepository,
        EnrollmentRepository enrollmentRepository,
        LessonCompletionRepository lessonCompletionRepository,
        QuizAttemptRepository quizAttemptRepository,
        GameProgressRepository gameProgressRepository,
        ApiMapper apiMapper,
        ObjectMapper objectMapper
    ) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.lessonRepository = lessonRepository;
        this.quizRepository = quizRepository;
        this.gameRepository = gameRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.lessonCompletionRepository = lessonCompletionRepository;
        this.quizAttemptRepository = quizAttemptRepository;
        this.gameProgressRepository = gameProgressRepository;
        this.apiMapper = apiMapper;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public List<ApiDtos.CourseCard> getPublicCourseCards() {
        return courseRepository.findAllByPublishedTrueOrderBySortOrderAsc().stream()
            .map(course -> apiMapper.toCourseCard(course, 0))
            .toList();
    }

    @Transactional(readOnly = true)
    public List<ApiDtos.CourseView> getPublicCourses() {
        return courseRepository.findAllByPublishedTrueOrderBySortOrderAsc().stream()
            .map(course -> apiMapper.toCourseView(course, 0, Set.of(), Map.of()))
            .toList();
    }

    @Transactional(readOnly = true)
    public ApiDtos.CourseView getPublicCourse(Long courseId) {
        Course course = courseRepository.findById(courseId)
            .filter(Course::getPublished)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
        return apiMapper.toCourseView(course, 0, Set.of(), Map.of());
    }

    @Transactional(readOnly = true)
    public List<ApiDtos.GameView> getPublicGames() {
        return gameRepository.findAllByPublishedTrueOrderByFeaturedDescTitleAsc().stream()
            .map(game -> apiMapper.toGameView(game, null))
            .toList();
    }

    @Transactional(readOnly = true)
    public List<ApiDtos.GameView> getStudentGames(AppUser user) {
        AppUser currentUser = loadManagedUser(user.getId());
        Map<Long, GameProgress> gameProgressMap = buildGameProgressMap(currentUser.getId());

        return gameRepository.findAllByPublishedTrueOrderByFeaturedDescTitleAsc().stream()
            .map(game -> apiMapper.toGameView(game, gameProgressMap.get(game.getId())))
            .toList();
    }

    @Transactional(readOnly = true)
    public List<ApiDtos.CourseView> getStudentCourses(AppUser user) {
        AppUser currentUser = loadManagedUser(user.getId());
        Set<Long> completedLessonIds = buildCompletedLessonSet(currentUser.getId());
        Map<Long, QuizAttempt> bestAttempts = buildBestAttemptMap(currentUser.getId());

        return courseRepository.findAllByPublishedTrueOrderBySortOrderAsc().stream()
            .map(course -> apiMapper.toCourseView(
                course,
                calculateCourseProgress(course, completedLessonIds, bestAttempts),
                completedLessonIds,
                bestAttempts
            ))
            .toList();
    }

    @Transactional(readOnly = true)
    public ApiDtos.CourseView getStudentCourse(AppUser user, Long courseId) {
        AppUser currentUser = loadManagedUser(user.getId());
        Set<Long> completedLessonIds = buildCompletedLessonSet(currentUser.getId());
        Map<Long, QuizAttempt> bestAttempts = buildBestAttemptMap(currentUser.getId());
        Course course = courseRepository.findById(courseId)
            .filter(Course::getPublished)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));

        return apiMapper.toCourseView(
            course,
            calculateCourseProgress(course, completedLessonIds, bestAttempts),
            completedLessonIds,
            bestAttempts
        );
    }

    @Transactional(readOnly = true)
    public ApiDtos.DashboardResponse getDashboard(AppUser user) {
        AppUser currentUser = loadManagedUser(user.getId());
        List<Course> courses = courseRepository.findAllByPublishedTrueOrderBySortOrderAsc();
        Set<Long> completedLessonIds = buildCompletedLessonSet(currentUser.getId());
        Map<Long, QuizAttempt> bestAttempts = buildBestAttemptMap(currentUser.getId());
        Map<Long, GameProgress> gameProgressMap = buildGameProgressMap(currentUser.getId());

        List<ApiDtos.CourseCard> featured = courses.stream()
            .filter(Course::getFeatured)
            .map(course -> apiMapper.toCourseCard(course, calculateCourseProgress(course, completedLessonIds, bestAttempts)))
            .toList();

        List<ApiDtos.CourseCard> myCourses = courses.stream()
            .map(course -> apiMapper.toCourseCard(course, calculateCourseProgress(course, completedLessonIds, bestAttempts)))
            .toList();

        List<ApiDtos.GameView> games = gameRepository.findAllByOrderByFeaturedDescTitleAsc().stream()
            .map(game -> apiMapper.toGameView(game, gameProgressMap.get(game.getId())))
            .toList();

        List<ApiDtos.AchievementCard> achievements = List.of(
            new ApiDtos.AchievementCard("Safe points", "Ты набрал " + currentUser.getSafePoints() + " очков цифровой осознанности.", "sun"),
            new ApiDtos.AchievementCard("Закрытые уроки", "Завершено " + completedLessonIds.size() + " уроков с практикой и видео.", "mint"),
            new ApiDtos.AchievementCard(
                "Пройденные игры",
                "Освоено " + gameProgressRepository.countByUserIdAndCompletedTrue(currentUser.getId()) + " игровых тренажеров.",
                "berry"
            )
        );

        return new ApiDtos.DashboardResponse(
            apiMapper.toUserSummary(currentUser),
            featured,
            myCourses,
            games,
            achievements
        );
    }

    @Transactional
    public ApiDtos.ActionResponse enroll(AppUser user, Long courseId) {
        AppUser currentUser = loadManagedUser(user.getId());
        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
        ensureEnrollment(currentUser, course);
        return new ApiDtos.ActionResponse("Курс добавлен в личный маршрут", 0, 0);
    }

    @Transactional
    public ApiDtos.ActionResponse completeLesson(AppUser user, Long lessonId) {
        AppUser currentUser = loadManagedUser(user.getId());
        Lesson lesson = lessonRepository.findById(lessonId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lesson not found"));

        Course course = lesson.getCourse();
        Enrollment enrollment = ensureEnrollment(currentUser, course);

        int earnedPoints = 0;
        if (!lessonCompletionRepository.existsByUserIdAndLessonId(currentUser.getId(), lessonId)) {
            LessonCompletion completion = new LessonCompletion();
            completion.setUser(currentUser);
            completion.setLesson(lesson);
            lessonCompletionRepository.save(completion);
            earnedPoints = 25;
            currentUser.addSafePoints(earnedPoints);
            userRepository.save(currentUser);
        }

        int progress = refreshEnrollment(currentUser, course, enrollment);
        return new ApiDtos.ActionResponse("Урок отмечен как завершенный", earnedPoints, progress);
    }

    @Transactional
    public ApiDtos.QuizSubmissionResponse submitQuiz(
        AppUser user,
        Long quizId,
        ApiDtos.QuizSubmissionRequest request
    ) {
        AppUser currentUser = loadManagedUser(user.getId());
        Quiz quiz = quizRepository.findById(quizId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Quiz not found"));
        Course course = quiz.getCourse();
        Enrollment enrollment = ensureEnrollment(currentUser, course);

        Set<Long> selectedIds = new HashSet<>(request.selectedOptionIds());
        List<ApiDtos.QuestionEvaluation> evaluations = new ArrayList<>();
        List<Map<String, Object>> answerSummary = new ArrayList<>();
        int score = 0;

        for (QuizQuestion question : quiz.getQuestions()) {
            QuizOption correctOption = question.getOptions().stream()
                .filter(QuizOption::getCorrect)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quiz configuration is invalid"));

            QuizOption selectedOption = question.getOptions().stream()
                .filter(option -> selectedIds.contains(option.getId()))
                .findFirst()
                .orElse(null);

            boolean correct = selectedOption != null && selectedOption.getId().equals(correctOption.getId());
            if (correct) {
                score++;
            }

            evaluations.add(new ApiDtos.QuestionEvaluation(
                question.getId(),
                question.getPrompt(),
                question.getExplanation(),
                correctOption.getText(),
                selectedOption != null ? selectedOption.getText() : "Не выбран ответ",
                correct
            ));

            Map<String, Object> summaryRow = new HashMap<>();
            summaryRow.put("questionId", question.getId());
            summaryRow.put("selectedOptionId", selectedOption != null ? selectedOption.getId() : null);
            summaryRow.put("correctOptionId", correctOption.getId());
            summaryRow.put("correct", correct);
            answerSummary.add(summaryRow);
        }

        int maxScore = quiz.getQuestions().size();
        int percentage = maxScore == 0 ? 0 : (int) Math.round(score * 100.0 / maxScore);
        boolean passed = percentage >= quiz.getPassingScore();

        QuizAttempt previousBest = quizAttemptRepository.findTopByUserIdAndQuizIdOrderByScoreDescSubmittedAtDesc(currentUser.getId(), quizId)
            .orElse(null);
        int earnedPoints = calculateQuizReward(previousBest, passed, score);

        QuizAttempt attempt = new QuizAttempt();
        attempt.setUser(currentUser);
        attempt.setQuiz(quiz);
        attempt.setScore(score);
        attempt.setMaxScore(maxScore);
        attempt.setPassed(passed);
        attempt.setAnswerSummaryJson(writeJson(answerSummary));
        quizAttemptRepository.save(attempt);

        if (earnedPoints > 0) {
            currentUser.addSafePoints(earnedPoints);
        }

        int progress = refreshEnrollment(currentUser, course, enrollment);
        return new ApiDtos.QuizSubmissionResponse(score, maxScore, passed, earnedPoints, progress, evaluations);
    }

    @Transactional
    public ApiDtos.GameCompletionResponse completeGame(
        AppUser user,
        Long gameId,
        ApiDtos.GameCompletionRequest request
    ) {
        AppUser currentUser = loadManagedUser(user.getId());
        Game game = gameRepository.findById(gameId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Game not found"));

        GameProgress progress = gameProgressRepository.findByUserIdAndGameId(currentUser.getId(), gameId)
            .orElseGet(() -> {
                GameProgress entity = new GameProgress();
                entity.setUser(currentUser);
                entity.setGame(game);
                return entity;
            });

        boolean wasCompleted = progress.getCompleted();
        int previousBest = progress.getBestScore();
        int newScore = request.score();

        progress.setLastScore(newScore);
        progress.setBestScore(Math.max(previousBest, newScore));
        progress.setCompleted(wasCompleted || newScore >= 70);
        progress.setLastPlayedAt(LocalDateTime.now());
        gameProgressRepository.save(progress);

        int earnedPoints = 0;
        if (!wasCompleted && progress.getCompleted()) {
            earnedPoints = game.getRewardPoints();
        } else if (newScore > previousBest) {
            earnedPoints = 10;
        }

        if (earnedPoints > 0) {
            currentUser.addSafePoints(earnedPoints);
        }

        return new ApiDtos.GameCompletionResponse(
            progress.getCompleted()
                ? "Игра завершена, ты получил новый опыт безопасности"
                : "Результат сохранен, попробуй побить свой рекорд",
            earnedPoints,
            progress.getBestScore(),
            progress.getCompleted()
        );
    }

    private int calculateQuizReward(QuizAttempt previousBest, boolean passed, int score) {
        if (passed && previousBest == null) {
            return 45;
        }
        if (passed && previousBest != null && !previousBest.getPassed()) {
            return 45;
        }
        if (previousBest != null && score > previousBest.getScore()) {
            return 20;
        }
        return 10;
    }

    private Enrollment ensureEnrollment(AppUser user, Course course) {
        return enrollmentRepository.findByUserIdAndCourseId(user.getId(), course.getId())
            .orElseGet(() -> {
                Enrollment enrollment = new Enrollment();
                enrollment.setUser(user);
                enrollment.setCourse(course);
                return enrollmentRepository.save(enrollment);
            });
    }

    private int refreshEnrollment(AppUser user, Course course, Enrollment enrollment) {
        long completedLessons = lessonCompletionRepository.countByUserIdAndLessonCourseId(user.getId(), course.getId());
        Map<Long, QuizAttempt> bestAttempts = buildBestAttemptMap(user.getId());
        long passedQuizzes = course.getQuizzes().stream()
            .filter(quiz -> {
                QuizAttempt attempt = bestAttempts.get(quiz.getId());
                return attempt != null && Boolean.TRUE.equals(attempt.getPassed());
            })
            .count();

        int progress = calculateCourseProgress(course, completedLessons, passedQuizzes);
        enrollment.setCompletedLessonsCount((int) completedLessons);
        enrollment.setPassedQuizzesCount((int) passedQuizzes);
        enrollment.setProgressPercent(progress);
        enrollment.setLastAccessedAt(LocalDateTime.now());
        enrollmentRepository.save(enrollment);
        return progress;
    }

    private int calculateCourseProgress(Course course, Set<Long> completedLessonIds, Map<Long, QuizAttempt> bestAttempts) {
        long completedLessons = course.getLessons().stream()
            .filter(lesson -> completedLessonIds.contains(lesson.getId()))
            .count();
        long passedQuizzes = course.getQuizzes().stream()
            .filter(quiz -> {
                QuizAttempt attempt = bestAttempts.get(quiz.getId());
                return attempt != null && Boolean.TRUE.equals(attempt.getPassed());
            })
            .count();
        return calculateCourseProgress(course, completedLessons, passedQuizzes);
    }

    private int calculateCourseProgress(Course course, long completedLessons, long passedQuizzes) {
        int totalUnits = course.getLessons().size() + course.getQuizzes().size();
        if (totalUnits == 0) {
            return 0;
        }
        return (int) Math.round(((completedLessons + passedQuizzes) * 100.0) / totalUnits);
    }

    private Set<Long> buildCompletedLessonSet(Long userId) {
        Set<Long> ids = new HashSet<>();
        lessonCompletionRepository.findAllByUserId(userId)
            .forEach(completion -> ids.add(completion.getLesson().getId()));
        return ids;
    }

    private Map<Long, QuizAttempt> buildBestAttemptMap(Long userId) {
        Map<Long, QuizAttempt> result = new HashMap<>();
        for (QuizAttempt attempt : quizAttemptRepository.findAllByUserId(userId)) {
            QuizAttempt current = result.get(attempt.getQuiz().getId());
            if (current == null
                || attempt.getScore() > current.getScore()
                || (attempt.getScore().equals(current.getScore()) && attempt.getSubmittedAt().isAfter(current.getSubmittedAt()))) {
                result.put(attempt.getQuiz().getId(), attempt);
            }
        }
        return result;
    }

    private Map<Long, GameProgress> buildGameProgressMap(Long userId) {
        Map<Long, GameProgress> result = new HashMap<>();
        for (GameProgress progress : gameProgressRepository.findAllByUserId(userId)) {
            result.put(progress.getGame().getId(), progress);
        }
        return result;
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to serialize quiz results");
        }
    }

    private AppUser loadManagedUser(Long userId) {
        return userRepository.findById(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }
}
