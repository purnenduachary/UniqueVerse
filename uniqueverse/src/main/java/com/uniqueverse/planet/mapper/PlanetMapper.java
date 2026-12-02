package com.uniqueverse.planet.mapper;

import com.uniqueverse.planet.dto.PlanetRequest;
import com.uniqueverse.planet.dto.PlanetResponse;
import com.uniqueverse.planet.entity.Planet;
import org.springframework.stereotype.Component;

@Component
public class PlanetMapper {

    public Planet toEntity(PlanetRequest request) {

        Planet planet = new Planet();

        planet.setName(request.getName());
        planet.setDescription(request.getDescription());
        planet.setInterestingFact(request.getInterestingFact());
        planet.setDistanceFromSunKm(request.getDistanceFromSunKm());
        planet.setRadiusKm(request.getRadiusKm());
        planet.setMassKg(request.getMassKg());
        planet.setOrbitalPeriodDays(request.getOrbitalPeriodDays());
        planet.setRotationPeriodHours(request.getRotationPeriodHours());
        planet.setType(request.getType());

        return planet;
    }

    public PlanetResponse toResponse(Planet planet) {
        return PlanetResponse.from(planet);
    }
}