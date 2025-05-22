package com.music.controller;

import com.music.dto.ArtistsDTO;
import com.music.dto.ArtistsPageQueryDTO;
import com.music.result.PageResult;
import com.music.result.Result;
import com.music.service.ArtistsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("/cont/artists")
@Slf4j
@Api(tags = "歌手接口")
public class ArtistsController {

    @Autowired
    private ArtistsService artistsService;

    @PostMapping
    @ApiOperation("新增歌手")
    public Result<String> save(@RequestBody ArtistsDTO artistsDTO){
        log.info("新增歌手：{}",artistsDTO);
        artistsService.save(artistsDTO);
        return Result.success();
    }

    @GetMapping("/page")
    @ApiOperation("歌手分页查询")
    public Result<PageResult> page(ArtistsPageQueryDTO artistsPageQueryDTO){
        log.info("歌手分页查询：{}",artistsPageQueryDTO);
        PageResult pageResult = artistsService.page(artistsPageQueryDTO);
        return Result.success(pageResult);
    }

    @DeleteMapping
    @ApiOperation("歌手批量删除")
    public Result<String> delete(@RequestParam List<Long> ids){
        log.info("歌手批量删除：{}",ids);
        artistsService.deleteBatch(ids);
        return Result.success();
    }

    @PutMapping
    @ApiOperation("修改歌手")
    public Result<String> update(@RequestBody ArtistsDTO artistsDTO){
        log.info("修改歌手:{}", artistsDTO);
        artistsService.update(artistsDTO);
        return Result.success();
    }
}
