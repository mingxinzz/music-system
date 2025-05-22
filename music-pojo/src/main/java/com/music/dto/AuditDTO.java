package com.music.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class AuditDTO implements Serializable {

    private Long id;

    private String resourceType; //专辑, 音乐

    private String rejectionReason;

}
