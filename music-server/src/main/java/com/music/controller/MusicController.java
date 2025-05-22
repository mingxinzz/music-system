package com.music.controller;

import com.music.dto.MusicDTO;
import com.music.dto.MusicPageQueryDTO;
import com.music.result.PageResult;
import com.music.result.Result;
import com.music.service.MusicService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("/cont/music")
@Slf4j
@Api(tags = "音乐接口")
public class MusicController {

    @Autowired
    private MusicService musicService;

    @PostMapping
    @ApiOperation("新增音乐")
    public Result<String> save(@RequestBody MusicDTO musicDTO){
        log.info("新增音乐：{}",musicDTO);
        musicService.save(musicDTO);
        return Result.success();
    }

    @GetMapping("/page")
    @ApiOperation("音乐分页查询")
    public Result<PageResult> page(MusicPageQueryDTO musicPageQueryDTO){
        log.info("音乐分页查询：{}",musicPageQueryDTO);
        PageResult pageResult = musicService.page(musicPageQueryDTO);
        return Result.success(pageResult);
    }

    @DeleteMapping
    @ApiOperation("音乐批量删除")
    public Result<String> delete(@RequestParam List<Long> ids){
        log.info("音乐批量删除：{}", ids);
        musicService.deleteBatch(ids);
        return Result.success();
    }

    @PutMapping
    @ApiOperation("修改音乐")
    public Result<String> update(@RequestBody MusicDTO musicDTO){
        log.info("修改音乐：{}", musicDTO);
        musicService.update(musicDTO);
        return Result.success();
    }
}
