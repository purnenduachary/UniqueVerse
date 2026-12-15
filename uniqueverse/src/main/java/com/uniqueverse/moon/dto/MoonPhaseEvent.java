
package com.uniqueverse.moon.dto;

public record MoonPhaseEvent(
        String phase,
        int year,
        int month,
        int day,
        String time
) {
}
