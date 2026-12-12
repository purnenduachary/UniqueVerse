
package com.uniqueverse.favorite.service;

import com.uniqueverse.apod.entity.ApodEntry;
import com.uniqueverse.apod.service.ApodService;
import com.uniqueverse.auth.entity.User;
import com.uniqueverse.auth.repository.UserRepository;
import com.uniqueverse.favorite.dto.ApodFavoriteResponse;
import com.uniqueverse.favorite.entity.ApodFavorite;
import com.uniqueverse.favorite.repository.ApodFavoriteRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ApodFavoriteService {

    private final ApodFavoriteRepository apodFavoriteRepository;
    private final UserRepository userRepository;
    private final ApodService apodService;

    public ApodFavoriteService(
            ApodFavoriteRepository apodFavoriteRepository,
            UserRepository userRepository,
            ApodService apodService
    ) {
        this.apodFavoriteRepository = apodFavoriteRepository;
        this.userRepository = userRepository;
        this.apodService = apodService;
    }

    @Transactional
    public void addFavorite(String username, LocalDate date) {

        if (apodFavoriteRepository
                .existsByUser_UsernameAndApodEntry_Date(username, date)) {
            return;
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new EntityNotFoundException("User not found"));

        ApodEntry apodEntry = apodService.getApodEntry(date);

        ApodFavorite favorite = new ApodFavorite();
        favorite.setUser(user);
        favorite.setApodEntry(apodEntry);

        apodFavoriteRepository.save(favorite);
    }


    @Transactional(readOnly = true)
    public List<ApodFavoriteResponse> getFavorites(String username) {

        return apodFavoriteRepository
                .findAllByUser_UsernameOrderByCreatedAtDesc(username)
                .stream()
                .map(favorite -> {
                    ApodEntry apod = favorite.getApodEntry();

                    return new ApodFavoriteResponse(
                            apod.getDate(),
                            apod.getTitle(),
                            apod.getExplanation(),
                            apod.getMediaType(),
                            apod.getUrl(),
                            apod.getHdurl(),
                            apod.getCopyright(),
                            favorite.getCreatedAt()
                    );
                })
                .toList();
    }


    @Transactional
    public void removeFavorite(String username, LocalDate date) {
        apodFavoriteRepository
                .deleteByUser_UsernameAndApodEntry_Date(username, date);
    }
}
