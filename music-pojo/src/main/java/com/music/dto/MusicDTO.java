package com.music.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Date;

@Data
public class MusicDTO implements Serializable {

    private Long id;

    private String title;

    private Long artistId;

    private Long albumId;

    private LocalDate releaseDate;

    private String time;

    private String language;

    private Long status;

    private String rejectionReason;

    private Long categoryId;
}
