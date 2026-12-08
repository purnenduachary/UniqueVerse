
package com.uniqueverse.apod.controller;

import com.uniqueverse.apod.dto.ApodResponse;
import com.uniqueverse.apod.service.ApodService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/apod")
public class ApodController {

    private final ApodService apodService;

    public ApodController(ApodService apodService) {
        this.apodService = apodService;
    }

    @GetMapping("/today")
    public ApodResponse getTodayApod() {
        return apodService.getLatestApod();
    }

    @GetMapping
    public ApodResponse getApodByDate(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {

        return apodService.getApod(
                date != null ? date : LocalDate.now()
        );
    }
}
