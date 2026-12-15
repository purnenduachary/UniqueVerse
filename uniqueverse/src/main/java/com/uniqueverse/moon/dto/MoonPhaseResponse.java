
package com.uniqueverse.moon.dto;

import java.util.List;

public record MoonPhaseResponse(
        String startDate,
        List<MoonPhaseEvent> phases
) {
}
