package com.example.demo.repository;

import com.example.demo.domain.Game;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GameRepository extends JpaRepository<Game, Long> {
    List<Game> findAllByOrderByFeaturedDescTitleAsc();
    List<Game> findAllByPublishedTrueOrderByFeaturedDescTitleAsc();
    Optional<Game> findBySlug(String slug);
}
