package com.uniqueverse.planet.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public class PlanetRequest {

    @NotBlank
    @Size(max = 100)
    private String name;

    private String description;

    @NotBlank
    private String interestingFact;

    @PositiveOrZero
    private Double distanceFromSunKm;

    @PositiveOrZero
    private Double radiusKm;

    @PositiveOrZero
    private Double massKg;

    @Positive
    private Double orbitalPeriodDays;

    @Positive
    private Double rotationPeriodHours;

    @NotBlank
    @Size(max = 50)
    private String type;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getInterestingFact() {
        return interestingFact;
    }

    public void setInterestingFact(String interestingFact) {
        this.interestingFact = interestingFact;
    }

    public Double getDistanceFromSunKm() {
        return distanceFromSunKm;
    }

    public void setDistanceFromSunKm(Double distanceFromSunKm) {
        this.distanceFromSunKm = distanceFromSunKm;
    }

    public Double getRadiusKm() {
        return radiusKm;
    }

    public void setRadiusKm(Double radiusKm) {
        this.radiusKm = radiusKm;
    }

    public Double getMassKg() {
        return massKg;
    }

    public void setMassKg(Double massKg) {
        this.massKg = massKg;
    }

    public Double getOrbitalPeriodDays() {
        return orbitalPeriodDays;
    }

    public void setOrbitalPeriodDays(Double orbitalPeriodDays) {
        this.orbitalPeriodDays = orbitalPeriodDays;
    }

    public Double getRotationPeriodHours() {
        return rotationPeriodHours;
    }

    public void setRotationPeriodHours(Double rotationPeriodHours) {
        this.rotationPeriodHours = rotationPeriodHours;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}