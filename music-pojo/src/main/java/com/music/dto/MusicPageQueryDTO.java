package com.music.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Date;

@Data
public class MusicPageQueryDTO implements Serializable {

    private int page;

    private int pageSize;

    private String title;

    private String artistName;

    private String albumTitle;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate beginTime;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endTime;

    private Long status;

    private String categoryName;
}
