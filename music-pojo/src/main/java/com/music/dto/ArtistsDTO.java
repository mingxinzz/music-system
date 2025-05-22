package com.music.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

@Data
public class ArtistsDTO implements Serializable {

    private Long id;

    private String name;

    private String gender;

    private LocalDate birthDate;

    private String introduction;
}
