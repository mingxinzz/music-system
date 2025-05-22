package com.music.controller;

import com.music.dto.AlbumsDTO;
import com.music.dto.AlbumsPageQueryDTO;
import com.music.result.PageResult;
import com.music.result.Result;
import com.music.service.AlbumsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("/cont/albums")
@Slf4j
@Api(tags = "专辑接口")
public class AlbumsController {

    @Autowired
    private AlbumsService albumsService;

    @PostMapping
    @ApiOperation("新增专辑")
    public Result<String> save(@RequestBody AlbumsDTO albumsDTO){
        log.info("新增专辑：{}",albumsDTO);
        albumsService.save(albumsDTO);
        return Result.success();
    }

    @GetMapping("/page")
    @ApiOperation("专辑分页查询")
    public Result<PageResult> page(AlbumsPageQueryDTO albumsPageQueryDTO){
        log.info("专辑分页查询：{}",albumsPageQueryDTO);
        PageResult pageResult = albumsService.page(albumsPageQueryDTO);
        return Result.success(pageResult);
    }

    @DeleteMapping
    @ApiOperation("专辑批量删除")
    public Result<String> delete(@RequestParam List<Long> ids){
        log.info("专辑批量删除：{}",ids);
        albumsService.deleteBatch(ids);
        return Result.success();
    }

    @PutMapping
    @ApiOperation("修改专辑")
    public Result<String> update(@RequestBody AlbumsDTO albumsDTO){
        log.info("修改专辑：{}", albumsDTO);
        albumsService.update(albumsDTO);
        return Result.success();
    }
}
