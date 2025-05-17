package com.music.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class ArtistsDTO implements Serializable {

    private Long id;

    private String name;

    private String gender;

    private String birth_date;

    private String introduction;

    private Long createUser;

    private Long updateUser;

}
