package com.music.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArtistsVO implements Serializable {

    private Long id;

    private String name;

    private String gender;

    private LocalDate birthDate;

    private String introduction;

    private LocalDateTime updateTime;
}
