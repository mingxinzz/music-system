package com.music.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class AlbumsDTO implements Serializable {

    private Long id;

    private Long artist_id;

    private String title;

    private String release_data;

    private String introduction;

    private String cover_image_path;

    private Long createUser;

    private Long updateUser;

}
