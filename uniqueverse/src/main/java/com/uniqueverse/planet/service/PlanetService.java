package com.uniqueverse.planet.service;

import com.uniqueverse.exception.ResourceNotFoundException;
import com.uniqueverse.planet.dto.PlanetRequest;
import com.uniqueverse.planet.dto.PlanetResponse;
import com.uniqueverse.planet.entity.Planet;
import com.uniqueverse.planet.mapper.PlanetMapper;
import com.uniqueverse.planet.repository.PlanetRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PlanetService {

    private final PlanetRepository planetRepository;
    private final PlanetMapper planetMapper;

    public PlanetService(
            PlanetRepository planetRepository,
            PlanetMapper planetMapper) {

        this.planetRepository = planetRepository;
        this.planetMapper = planetMapper;
    }

    public Page<PlanetResponse> getAllPlanets(
            String query,
            String type,
            Pageable pageable) {

        return planetRepository
                .findByFilters(query, type, pageable)
                .map(planetMapper::toResponse);
    }

    public PlanetResponse getPlanetById(Long id) {

        Planet planet = planetRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Planet not found with id: " + id));

        return planetMapper.toResponse(planet);
    }

    @Transactional
    public PlanetResponse createPlanet(PlanetRequest request) {

        Planet planet = planetMapper.toEntity(request);

        Planet savedPlanet = planetRepository.save(planet);

        return planetMapper.toResponse(savedPlanet);
    }

    @Transactional
    public PlanetResponse updatePlanet(
            Long id,
            PlanetRequest request) {

        Planet existingPlanet = planetRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Planet not found with id: " + id));

        existingPlanet.setName(request.getName());
        existingPlanet.setDescription(request.getDescription());
        existingPlanet.setInterestingFact(
                request.getInterestingFact());
        existingPlanet.setDistanceFromSunKm(
                request.getDistanceFromSunKm());
        existingPlanet.setRadiusKm(
                request.getRadiusKm());
        existingPlanet.setMassKg(
                request.getMassKg());
        existingPlanet.setOrbitalPeriodDays(
                request.getOrbitalPeriodDays());
        existingPlanet.setRotationPeriodHours(
                request.getRotationPeriodHours());
        existingPlanet.setType(request.getType());

        return planetMapper.toResponse(existingPlanet);
    }

    @Transactional
    public void deletePlanet(Long id) {

        Planet planet = planetRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Planet not found with id: " + id));

        planetRepository.delete(planet);
    }

    public PlanetResponse getPlanetByName(String name) {

        Planet planet = planetRepository.findByName(name)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Planet not found with name: " + name));

        return planetMapper.toResponse(planet);
    }

    public List<PlanetResponse> comparePlanets(List<Long> ids) {

        List<Planet> planets = planetRepository.findAllById(ids);

        if (planets.size() != ids.size()) {
            throw new ResourceNotFoundException(
                    "One or more planets not found"
            );
        }

        return planets.stream()
                .map(planetMapper::toResponse)
                .toList();
    }
}