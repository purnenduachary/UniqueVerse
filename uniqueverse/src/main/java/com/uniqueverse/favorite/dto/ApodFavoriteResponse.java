
package com.uniqueverse.favorite.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ApodFavoriteResponse {

    private LocalDate date;
    private String title;
    private String explanation;
    private String mediaType;
    private String url;
    private String hdurl;
    private String copyright;
    private LocalDateTime favoritedAt;

    public ApodFavoriteResponse(
            LocalDate date,
            String title,
            String explanation,
            String mediaType,
            String url,
            String hdurl,
            String copyright,
            LocalDateTime favoritedAt) {

        this.date = date;
        this.title = title;
        this.explanation = explanation;
        this.mediaType = mediaType;
        this.url = url;
        this.hdurl = hdurl;
        this.copyright = copyright;
        this.favoritedAt = favoritedAt;
    }

    public LocalDate getDate() { return date; }
    public String getTitle() { return title; }
    public String getExplanation() { return explanation; }
    public String getMediaType() { return mediaType; }
    public String getUrl() { return url; }
    public String getHdurl() { return hdurl; }
    public String getCopyright() { return copyright; }
    public LocalDateTime getFavoritedAt() { return favoritedAt; }
}
