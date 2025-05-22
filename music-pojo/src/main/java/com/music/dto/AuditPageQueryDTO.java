package com.music.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class AuditPageQueryDTO implements Serializable {

    private int page;

    private int pageSize;

    private String title; //"专辑名称","音乐名称"

    private Long type; //0:专辑, 1:音乐

    private Long status;

}
