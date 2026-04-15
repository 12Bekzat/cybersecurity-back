package com.example.demo.repository;

import com.example.demo.domain.GameProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GameProgressRepository extends JpaRepository<GameProgress, Long> {
    Optional<GameProgress> findByUserIdAndGameId(Long userId, Long gameId);
    List<GameProgress> findAllByUserId(Long userId);
    long countByUserIdAndCompletedTrue(Long userId);
    void deleteAllByGameId(Long gameId);
}
