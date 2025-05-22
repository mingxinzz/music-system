package com.music.entity;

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
public class Music implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String title;

    private Long artistId;

    private Long albumId;

    private LocalDate releaseDate;

    private String time;

    private String language;

    private Integer playTimes;

    private Long status;

    private String rejectionReason;

    //@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    //@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    private Long createUser;

    private Long updateUser;

}
