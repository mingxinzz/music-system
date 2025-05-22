package com.music.service.impl;

import com.music.mapper.BoardMapper;
import com.music.service.BoardService;
import com.music.vo.NumBoardVO;
import com.music.vo.TopBoardVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BoardServiceImpl implements BoardService {

    @Autowired
    private BoardMapper boardMapper;

    @Override
    public NumBoardVO getNumsView() {
        return boardMapper.getNums();
    }

    @Override
    public List<TopBoardVO> getTopView() {
        return boardMapper.getTop();
    }
}
