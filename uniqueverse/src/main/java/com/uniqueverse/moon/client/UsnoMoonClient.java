
package com.uniqueverse.moon.client;

import tools.jackson.databind.JsonNode;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;

@Component
public class UsnoMoonClient {

    private final RestClient restClient;

    public UsnoMoonClient(RestClient.Builder builder) {

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(
                java.time.Duration.ofSeconds(3)
        );
        factory.setReadTimeout(
                java.time.Duration.ofSeconds(5)
        );

        this.restClient = builder
                .baseUrl("https://aa.usno.navy.mil")
                .requestFactory(factory)
                .build();
    }

    public JsonNode getDailyMoonData(
            LocalDate date,
            double latitude,
            double longitude,
            double timezone
    ) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/rstt/oneday")
                        .queryParam("date", date)
                        .queryParam(
                                "coords",
                                latitude + "," + longitude
                        )
                        .queryParam("tz", timezone)
                        .build()
                )
                .retrieve()
                .body(JsonNode.class);
    }

    public JsonNode getUpcomingPhases(
            LocalDate date,
            int count
    ) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/moon/phases/date")
                        .queryParam("date", date)
                        .queryParam("nump", count)
                        .build()
                )
                .retrieve()
                .body(JsonNode.class);
    }
}
