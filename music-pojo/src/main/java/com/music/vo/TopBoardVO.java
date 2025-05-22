package com.music.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopBoardVO implements Serializable {

    private Integer top;

    private String title;

    private String artistName;

    private String playTimes;

}

