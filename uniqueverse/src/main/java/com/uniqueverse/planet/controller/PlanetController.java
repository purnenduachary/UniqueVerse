package com.uniqueverse.planet.controller;

import com.uniqueverse.common.response.PageResponse;
import com.uniqueverse.planet.dto.PlanetRequest;
import com.uniqueverse.planet.dto.PlanetResponse;
import com.uniqueverse.planet.service.PlanetService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class PlanetController {

    private final PlanetService planetService;

    public PlanetController(PlanetService planetService) {
        this.planetService = planetService;
    }

    @GetMapping("/api/v1/planets")
    public PageResponse<PlanetResponse> getAllPlanets(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String type,
            @PageableDefault(page = 0, size = 10) Pageable pageable) {

        Page<PlanetResponse> planets =
                planetService.getAllPlanets(
                        query,
                        type,
                        pageable
                );

        return new PageResponse<>(planets);
    }

    @GetMapping("/api/v1/planets/{id}")
    public PlanetResponse getPlanetById(
            @PathVariable Long id) {

        return planetService.getPlanetById(id);
    }

    @PostMapping("/api/v1/planets")
    public ResponseEntity<PlanetResponse> createPlanet(
            @Valid @RequestBody PlanetRequest request) {

        PlanetResponse response =
                planetService.createPlanet(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PutMapping("/api/v1/planets/{id}")
    public ResponseEntity<PlanetResponse> updatePlanet(
            @PathVariable Long id,
            @Valid @RequestBody PlanetRequest request) {

        PlanetResponse response =
                planetService.updatePlanet(id, request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/api/v1/planets/{id}")
    public ResponseEntity<Void> deletePlanet(
            @PathVariable Long id) {

        planetService.deletePlanet(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/v1/planets/name/{name}")
    public PlanetResponse getPlanetByName(
            @PathVariable String name) {

        return planetService.getPlanetByName(name);
    }

    @GetMapping("/api/v1/planets/compare")
    public List<PlanetResponse> comparePlanets(
            @RequestParam List<Long> ids) {

        return planetService.comparePlanets(ids);
    }
}