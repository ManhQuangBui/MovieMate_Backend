package com.moviemate.backend.dto.response;

import java.math.BigDecimal;
public class MovieListResponse {

    private Integer movieId;
    private String title;
    private String posterUrl;
    private Integer duration;
    private BigDecimal rating;


    public MovieListResponse() {
    }

    public MovieListResponse(
            Integer movieId,
            String title,
            String posterUrl,
            Integer duration,
            BigDecimal rating
    ) {
        this.movieId = movieId;
        this.title = title;
        this.posterUrl = posterUrl;
        this.duration = duration;
        this.rating = rating;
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

    public String getPosterUrl() {
        return posterUrl;
    }

    public void setPosterUrl(String posterUrl) {
        this.posterUrl = posterUrl;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }

}
