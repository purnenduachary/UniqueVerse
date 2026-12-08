
package com.uniqueverse.apod.client;

import com.uniqueverse.apod.dto.ApodResponse;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
public class NasaApodClient {

    private final RestClient restClient;

    private static final DateTimeFormatter NASA_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyMMdd");

    public NasaApodClient(RestClient.Builder builder) {

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(java.time.Duration.ofSeconds(3));
        factory.setReadTimeout(java.time.Duration.ofSeconds(5));

        this.restClient = builder
                .baseUrl("https://science.nasa.gov")
                .requestFactory(factory)
                .build();
    }

    public ApodResponse getApod(LocalDate date) {

        String dateCode = date.format(NASA_DATE_FORMAT);

        return restClient.get()
                .uri("/wp-json/wp/v2/apod-basic/{dateCode}", dateCode)
                .retrieve()
                .body(ApodResponse.class);
    }

    public ApodResponse getLatestApod() {

        return restClient.get()
                .uri("/wp-json/wp/v2/apod-basic")
                .retrieve()
                .body(ApodResponse.class);
    }
}
