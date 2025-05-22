package com.music.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class CategoriesPageQueryDTO implements Serializable {

    private int page;

    private int pageSize;

    private String categoryName;

    private String introduction;

}
