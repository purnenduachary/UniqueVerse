
package com.uniqueverse.moon.service;

import tools.jackson.databind.JsonNode;
import com.uniqueverse.moon.client.UsnoMoonClient;
import com.uniqueverse.moon.dto.MoonDailyResponse;
import com.uniqueverse.moon.dto.MoonPhaseEvent;
import com.uniqueverse.moon.dto.MoonPhaseResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class MoonService {

    private final UsnoMoonClient moonClient;

    public MoonService(UsnoMoonClient moonClient) {
        this.moonClient = moonClient;
    }

    public MoonDailyResponse getDailyMoonData(
            LocalDate date,
            double latitude,
            double longitude,
            double timezone
    ) {
        try {
            JsonNode response = moonClient.getDailyMoonData(
                    date, latitude, longitude, timezone
            );

            if (response.has("error")) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        response.path("error").asText()
                );
            }

            JsonNode data = response
                    .path("properties")
                    .path("data");

            if (data.isMissingNode()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Invalid response received from USNO."
                );
            }

            String illuminationText =
                    data.path("fracillum").asText();

            double illumination = Double.parseDouble(
                    illuminationText.replace("%", "").trim()
            );

            JsonNode closestPhase = data.path("closestphase");

            return new MoonDailyResponse(
                    date.toString(),
                    latitude,
                    longitude,
                    illumination,
                    data.path("curphase").asText(null),
                    getPhenomenonTime(data, "rise"),
                    getPhenomenonTime(data, "set"),
                    getPhenomenonTime(data, "transit"),
                    closestPhase.path("phase").asText(null)
            );

        } catch (RestClientException ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "USNO Moon service is currently unavailable."
            );
        }
    }

    public MoonPhaseResponse getUpcomingPhases(
            LocalDate date,
            int count
    ) {
        try {
            JsonNode response =
                    moonClient.getUpcomingPhases(date, count);

            if (response.has("error")) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        response.path("error").asText()
                );
            }

            List<MoonPhaseEvent> phases = new ArrayList<>();

            for (JsonNode phase : response.path("phasedata")) {
                phases.add(new MoonPhaseEvent(
                        phase.path("phase").asText(),
                        phase.path("year").asInt(),
                        phase.path("month").asInt(),
                        phase.path("day").asInt(),
                        phase.path("time").asText()
                ));
            }

            return new MoonPhaseResponse(
                    date.toString(),
                    phases
            );

        } catch (RestClientException ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "USNO Moon service is currently unavailable."
            );
        }
    }

    private String getPhenomenonTime(
            JsonNode data,
            String keyword
    ) {
        for (JsonNode phenomenon : data.path("moondata")) {
            String name = phenomenon.path("phen").asText();

            if (name.toLowerCase().contains(keyword)) {
                return phenomenon.path("time").asText(null);
            }
        }

        return null;
    }
}
