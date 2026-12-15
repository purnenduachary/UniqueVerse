
package com.uniqueverse.moon.controller;

import com.uniqueverse.moon.dto.MoonDailyResponse;
import com.uniqueverse.moon.dto.MoonPhaseResponse;
import com.uniqueverse.moon.service.MoonService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/moon")
public class MoonController {

    private final MoonService moonService;

    public MoonController(MoonService moonService) {
        this.moonService = moonService;
    }

    @GetMapping("/daily")
    public MoonDailyResponse getDailyMoonData(
            @RequestParam
            double latitude,

            @RequestParam
            double longitude,

            @RequestParam(defaultValue = "5.5")
            double timezone,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date
    ) {
        validateCoordinates(latitude, longitude, timezone);

        return moonService.getDailyMoonData(
                date != null ? date : LocalDate.now(),
                latitude,
                longitude,
                timezone
        );
    }

    @GetMapping("/phases")
    public MoonPhaseResponse getUpcomingPhases(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date,

            @RequestParam(defaultValue = "8")
            int count
    ) {
        if (count < 1 || count > 99) {
            throw new IllegalArgumentException(
                    "Count must be between 1 and 99."
            );
        }

        return moonService.getUpcomingPhases(
                date != null ? date : LocalDate.now(),
                count
        );
    }

    private void validateCoordinates(
            double latitude,
            double longitude,
            double timezone
    ) {
        if (latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException(
                    "Latitude must be between -90 and 90."
            );
        }

        if (longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException(
                    "Longitude must be between -180 and 180."
            );
        }

        if (timezone < -12 || timezone > 14) {
            throw new IllegalArgumentException(
                    "Timezone must be between -12 and +14."
            );
        }
    }
}
