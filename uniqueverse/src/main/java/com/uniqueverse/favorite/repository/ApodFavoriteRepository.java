
package com.uniqueverse.favorite.repository;

import com.uniqueverse.favorite.entity.ApodFavorite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ApodFavoriteRepository extends JpaRepository<ApodFavorite, Long> {

    List<ApodFavorite> findAllByUser_UsernameOrderByCreatedAtDesc(String username);

    Optional<ApodFavorite> findByUser_UsernameAndApodEntry_Date(
            String username,
            LocalDate date
    );

    boolean existsByUser_UsernameAndApodEntry_Date(
            String username,
            LocalDate date
    );

    void deleteByUser_UsernameAndApodEntry_Date(
            String username,
            LocalDate date
    );
}
