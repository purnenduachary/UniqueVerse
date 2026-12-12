
package com.uniqueverse.favorite.controller;

import com.uniqueverse.favorite.dto.ApodFavoriteResponse;
import com.uniqueverse.favorite.entity.ApodFavorite;
import com.uniqueverse.favorite.service.ApodFavoriteService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/favorites/apod")
public class ApodFavoriteController {

    private final ApodFavoriteService apodFavoriteService;

    public ApodFavoriteController(
            ApodFavoriteService apodFavoriteService) {
        this.apodFavoriteService = apodFavoriteService;
    }

    @PutMapping("/{date}")
    public ResponseEntity<Void> addFavorite(
            @PathVariable LocalDate date,
            Authentication authentication) {

        apodFavoriteService.addFavorite(
                authentication.getName(),
                date
        );

        return ResponseEntity.noContent().build();
    }


    @GetMapping
    public ResponseEntity<List<ApodFavoriteResponse>> getFavorites(
            Authentication authentication) {

        List<ApodFavoriteResponse> favorites =
                apodFavoriteService.getFavorites(
                        authentication.getName()
                );

        return ResponseEntity.ok(favorites);
    }



    @DeleteMapping("/{date}")
    public ResponseEntity<Void> removeFavorite(
            @PathVariable LocalDate date,
            Authentication authentication) {

        apodFavoriteService.removeFavorite(
                authentication.getName(),
                date
        );

        return ResponseEntity.noContent().build();
    }
}
