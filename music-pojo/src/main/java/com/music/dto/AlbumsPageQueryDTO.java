package com.music.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;

@Data
public class AlbumsPageQueryDTO implements Serializable {

    private int page;

    private int pageSize;

    private String artistName;

    private String title;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate beginTime;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endTime;

    private String coverImagePath;

    private Long status;

    private String rejectionReason;
}
