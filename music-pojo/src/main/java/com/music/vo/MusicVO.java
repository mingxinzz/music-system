package com.music.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MusicVO implements Serializable {

    private Long id;

    private String title;

    private String artistName;

    private String albumTitle;

    private LocalDate releaseDate;

    private String time;

    private String language;

    private Integer playTimes;

    private Long status;

    private String rejectionReason;

    private String categoryName;

    private LocalDateTime updateTime;

    private String updateUser; //上传者
}
