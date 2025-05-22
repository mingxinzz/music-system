package com.music.controller;

import com.music.result.Result;
import com.music.service.BoardService;
import com.music.vo.NumBoardVO;
import com.music.vo.TopBoardVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("/cont/Board")
@Slf4j
@Api(tags = "仪表盘接口")
public class BoardController {

    @Autowired
    private BoardService boardService;

    @GetMapping("/viewNum")
    @ApiOperation("总数展示")
    public Result<NumBoardVO> numView(){
        return Result.success(boardService.getNumsView());
    }

    @GetMapping("/viewTop")
    @ApiOperation("音乐播放量排行展示")
    public Result<List<TopBoardVO>> topView(){
        return Result.success(boardService.getTopView());
    }
}
