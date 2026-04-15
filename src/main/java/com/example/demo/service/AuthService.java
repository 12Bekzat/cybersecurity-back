package com.example.demo.service;

import com.example.demo.domain.AppUser;
import com.example.demo.domain.UserRole;
import com.example.demo.dto.ApiDtos;
import com.example.demo.repository.AppUserRepository;
import com.example.demo.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final ApiMapper apiMapper;

    public AuthService(
        AppUserRepository userRepository,
        PasswordEncoder passwordEncoder,
        AuthenticationManager authenticationManager,
        JwtService jwtService,
        ApiMapper apiMapper
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.apiMapper = apiMapper;
    }

    @Transactional
    public ApiDtos.AuthResponse register(ApiDtos.RegisterRequest request) {
        String username = normalizeUsername(request.username());
        if (userRepository.existsByUsername(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
        }

        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName().trim());
        user.setAge(request.age());
        user.setCity(request.city().trim());
        user.setGradeLevel(request.gradeLevel().trim());
        user.setRole(UserRole.STUDENT);
        user.setSafePoints(120);
        user.setStreakDays(1);

        AppUser saved = userRepository.save(user);
        return new ApiDtos.AuthResponse(jwtService.generateToken(saved), apiMapper.toUserSummary(saved));
    }

    public ApiDtos.AuthResponse login(ApiDtos.AuthRequest request) {
        String username = normalizeUsername(request.username());
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(username, request.password())
        );
        AppUser user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        return new ApiDtos.AuthResponse(jwtService.generateToken(user), apiMapper.toUserSummary(user));
    }

    public ApiDtos.UserSummary me(AppUser user) {
        return apiMapper.toUserSummary(user);
    }

    private String normalizeUsername(String username) {
        return username.trim().toLowerCase();
    }
}
