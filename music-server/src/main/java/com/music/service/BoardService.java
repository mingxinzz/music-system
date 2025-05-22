package com.music.service;

import com.music.vo.NumBoardVO;
import com.music.vo.TopBoardVO;

import java.util.List;

public interface BoardService {
    NumBoardVO getNumsView();


    List<TopBoardVO> getTopView();
}
