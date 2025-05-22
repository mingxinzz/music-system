package com.music.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditVO implements Serializable {

    private Long id;

    private String title;

    private String resourceType; //专辑, 音乐

    private LocalDateTime updateTime;

    private Long status;

    private String rejectionReason;

    private String updateUser; //上传者
}
