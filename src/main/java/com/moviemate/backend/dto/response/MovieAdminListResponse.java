package com.moviemate.backend.dto.response;

public class MovieAdminListResponse {

    private Integer id;
    private String title;
    private String posterUrl;
    private Integer duration;
    private String status;

    public MovieAdminListResponse(
            Integer id,
            String title,
            String posterUrl,
            Integer duration,
            String status
    ) {
        this.id = id;
        this.title = title;
        this.posterUrl = posterUrl;
        this.duration = duration;
        this.status = status;
    }

    public Integer getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public Integer getDuration() {
        return duration;
    }

    public String getStatus() {
        return status;
    }
}