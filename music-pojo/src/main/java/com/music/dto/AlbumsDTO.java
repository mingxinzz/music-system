package com.music.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Date;

@Data
public class AlbumsDTO implements Serializable {

    private Long id;

    private Long artistId;

    private String title;

    private LocalDate releaseDate;

    private String introduction;

    private String coverImagePath;

    private Long status;

    private String rejectionReason;

}
