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
public class AlbumsVO implements Serializable {

    private Long id;

    private Long artistId;

    private String artistName;

    private String title;

    private LocalDate releaseDate;

    private String introduction;

    private String coverImagePath;

    private Long status;

    private String rejectionReason;

    private LocalDateTime updateTime;

    private String updateUser; //上传者

}

