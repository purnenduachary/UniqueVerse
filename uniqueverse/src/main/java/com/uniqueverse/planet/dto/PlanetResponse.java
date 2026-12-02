package com.uniqueverse.planet.dto;

import com.uniqueverse.planet.entity.Planet;

import java.time.LocalDateTime;

public class PlanetResponse {

    private Long id;
    private String name;
    private String description;
    private String interestingFact;
    private Double distanceFromSunKm;
    private Double radiusKm;
    private Double massKg;
    private Double orbitalPeriodDays;
    private Double rotationPeriodHours;
    private String type;
    private LocalDateTime createdAt;

    public static PlanetResponse from(Planet planet) {

        PlanetResponse response = new PlanetResponse();

        response.id = planet.getId();
        response.name = planet.getName();
        response.description = planet.getDescription();
        response.interestingFact = planet.getInterestingFact();
        response.distanceFromSunKm = planet.getDistanceFromSunKm();
        response.radiusKm = planet.getRadiusKm();
        response.massKg = planet.getMassKg();
        response.orbitalPeriodDays = planet.getOrbitalPeriodDays();
        response.rotationPeriodHours = planet.getRotationPeriodHours();
        response.type = planet.getType();
        response.createdAt = planet.getCreatedAt();

        return response;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getInterestingFact() {
        return interestingFact;
    }

    public Double getDistanceFromSunKm() {
        return distanceFromSunKm;
    }

    public Double getRadiusKm() {
        return radiusKm;
    }

    public Double getMassKg() {
        return massKg;
    }

    public Double getOrbitalPeriodDays() {
        return orbitalPeriodDays;
    }

    public Double getRotationPeriodHours() {
        return rotationPeriodHours;
    }

    public String getType() {
        return type;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}