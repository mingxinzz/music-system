package com.music.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class EmployeePageQueryDTO implements Serializable {

    private int page;

    private int pageSize;

    private String name;

    private String username;

    private Integer status;

    private Integer identity;

}
