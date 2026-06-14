package com.moviemate.backend.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public class MovieDetailResponse {

    private Integer movieId;
    private String title;
    private String description;
    private String posterUrl;
    private String trailerUrl;
    private Integer duration;
    private LocalDate releaseDate;
    private BigDecimal rating;
    private String status;

    public MovieDetailResponse() {
    }

    public MovieDetailResponse(
            Integer movieId,
            String title,
            String description,
            String posterUrl,
            String trailerUrl,
            Integer duration,
            LocalDate releaseDate,
            BigDecimal rating,
            String status
    ) {
        this.movieId = movieId;
        this.title = title;
        this.description = description;
        this.posterUrl = posterUrl;
        this.trailerUrl = trailerUrl;
        this.duration = duration;
        this.releaseDate = releaseDate;
        this.rating = rating;
        this.status = status;
    }

    public Integer getMovieId() {
        return movieId;
    }

    public void setMovieId(Integer movieId) {
        this.movieId = movieId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public void setPosterUrl(String posterUrl) {
        this.posterUrl = posterUrl;
    }

    public String getTrailerUrl() {
        return trailerUrl;
    }

    public void setTrailerUrl(String trailerUrl) {
        this.trailerUrl = trailerUrl;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}