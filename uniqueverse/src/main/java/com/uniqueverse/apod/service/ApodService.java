
package com.uniqueverse.apod.service;

import com.uniqueverse.apod.client.NasaApodClient;
import com.uniqueverse.apod.dto.ApodResponse;
import com.uniqueverse.apod.entity.ApodEntry;
import com.uniqueverse.apod.repository.ApodRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

@Service
public class ApodService {

    private final NasaApodClient nasaApodClient;
    private final ApodRepository apodRepository;

    public ApodService(
            NasaApodClient nasaApodClient,
            ApodRepository apodRepository) {

        this.nasaApodClient = nasaApodClient;
        this.apodRepository = apodRepository;
    }

    public ApodResponse getApod(LocalDate date) {

        return apodRepository.findById(date)
                .map(this::toResponse)
                .orElseGet(() -> fetchFromNasa(date));
    }

    // Returns the persisted APOD entity for favorite operations
    public ApodEntry getApodEntry(LocalDate date) {

        return apodRepository.findById(date)
                .orElseGet(() -> fetchEntryFromNasa(date));
    }

    private ApodEntry fetchEntryFromNasa(LocalDate date) {

        try {
            ApodResponse response = nasaApodClient.getApod(date);

            ApodEntry entry = toEntity(response);

            return apodRepository.save(entry);

        } catch (RestClientException ex) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "NASA APOD service is currently unavailable."
            );
        }
    }

    private ApodResponse fetchFromNasa(LocalDate date) {

        try {
            ApodResponse response = nasaApodClient.getApod(date);

            ApodEntry entry = toEntity(response);
            apodRepository.save(entry);

            return response;

        } catch (RestClientException ex) {

            return apodRepository.findTopByOrderByDateDesc()
                    .map(this::toResponse)
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.SERVICE_UNAVAILABLE,
                                    "NASA APOD service is currently unavailable."
                            )
                    );
        }
    }

    private ApodEntry toEntity(ApodResponse response) {

        ApodEntry entry = new ApodEntry();

        entry.setDate(LocalDate.parse(response.getDate()));
        entry.setTitle(response.getTitle());
        entry.setExplanation(response.getExplanation());
        entry.setMediaType(response.getMediaType());
        entry.setUrl(response.getUrl());
        entry.setHdurl(response.getHdurl());
        entry.setCopyright(response.getCopyright());

        return entry;
    }

    private ApodResponse toResponse(ApodEntry entry) {

        ApodResponse response = new ApodResponse();

        response.setDate(entry.getDate().toString());
        response.setTitle(entry.getTitle());
        response.setExplanation(entry.getExplanation());
        response.setMediaType(entry.getMediaType());
        response.setUrl(entry.getUrl());
        response.setHdurl(entry.getHdurl());
        response.setCopyright(entry.getCopyright());

        return response;
    }

    public ApodResponse getLatestApod() {

        try {
            ApodResponse response = nasaApodClient.getLatestApod();

            LocalDate publishedDate =
                    LocalDate.parse(response.getDate());

            return apodRepository.findById(publishedDate)
                    .map(this::toResponse)
                    .orElseGet(() ->
                            toResponse(apodRepository.save(toEntity(response)))
                    );

        } catch (RestClientException ex) {

            return apodRepository.findTopByOrderByDateDesc()
                    .map(this::toResponse)
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.SERVICE_UNAVAILABLE,
                                    "NASA APOD service is unavailable and no cached entry exists."
                            )
                    );
        }
    }
}
