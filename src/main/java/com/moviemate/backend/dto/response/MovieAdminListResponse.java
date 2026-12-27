package com.moviemate.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MovieAdminListResponse {

    private Integer id;
    private String title;
    private String posterUrl;
    private Integer duration;
    private String status;
}
