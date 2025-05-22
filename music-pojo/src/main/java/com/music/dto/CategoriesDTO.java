package com.music.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class CategoriesDTO implements Serializable {

    private Long id;

    private String categoryName;

    private String introduction;

}
