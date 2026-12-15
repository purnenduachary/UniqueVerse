
package com.uniqueverse.moon.dto;

public record MoonDailyResponse(
        String date,
        double latitude,
        double longitude,
        double illuminationPercent,
        String currentPhase,
        String moonrise,
        String moonset,
        String moonTransit,
        String closestPhase
) {
}
