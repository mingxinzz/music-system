package com.music.controller;

import com.music.dto.CategoriesDTO;
import com.music.dto.CategoriesPageQueryDTO;
import com.music.dto.MusicDTO;
import com.music.dto.MusicPageQueryDTO;
import com.music.result.PageResult;
import com.music.result.Result;
import com.music.service.CategoriesService;
import com.music.service.MusicService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("/cont/Categories")
@Slf4j
@Api(tags = "类别接口")
public class CategoriesController {

    @Autowired
    private CategoriesService categoriesService;

    @PostMapping
    @ApiOperation("新增类别")
    public Result<String> save(@RequestBody CategoriesDTO categoriesDTO){
        log.info("新增类别：{}",categoriesDTO);
        categoriesService.save(categoriesDTO);
        return Result.success();
    }

    @GetMapping("/page")
    @ApiOperation("类别分页查询")
    public Result<PageResult> page(CategoriesPageQueryDTO categoriesPageQueryDTO){
        log.info("类别分页查询：{}",categoriesPageQueryDTO);
        PageResult pageResult = categoriesService.page(categoriesPageQueryDTO);
        return Result.success(pageResult);
    }

    @DeleteMapping
    @ApiOperation("类别删除")
    public Result<String> delete(Long id){
        log.info("类别删除：{}",id);
        categoriesService.delete(id);
        return Result.success();
    }

    @PutMapping
    @ApiOperation("修改类别")
    public Result<String> update(@RequestBody CategoriesDTO categoriesDTO){
        log.info("修改类别：{}", categoriesDTO);
        categoriesService.update(categoriesDTO);
        return Result.success();
    }
}
