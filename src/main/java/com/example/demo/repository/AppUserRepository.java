package com.example.demo.repository;

import com.example.demo.domain.AppUser;
import com.example.demo.domain.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByUsername(String username);
    boolean existsByUsername(String username);
    long countByRole(UserRole role);
    List<AppUser> findAllByOrderByCreatedAtDesc();
}
