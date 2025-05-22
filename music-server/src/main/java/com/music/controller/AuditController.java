package com.music.controller;

import com.music.constant.MessageConstant;
import com.music.dto.AuditDTO;
import com.music.dto.AuditPageQueryDTO;
import com.music.exception.IncorrectFileTypeException;
import com.music.result.PageResult;
import com.music.result.Result;
import com.music.service.AlbumsService;
import com.music.service.AuditService;
import com.music.service.MusicService;
import com.music.vo.AlbumsVO;
import com.music.vo.MusicVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@CrossOrigin
@RestController
@RequestMapping("/cont/Audit")
@Slf4j
@Api(tags = "审核接口")

public class AuditController {

    @Autowired
    private AuditService auditService;
    @Autowired
    private MusicService musicService;
    @Autowired
    private AlbumsService albumsService;

    @GetMapping("/page")
    @ApiOperation("审核分页查询")
    public Result<PageResult> page(AuditPageQueryDTO auditPageQueryDTO) {
        log.info("审核分页查询：{}", auditPageQueryDTO);
        PageResult pageResult = auditService.page(auditPageQueryDTO);
        return Result.success(pageResult);
    }

    @GetMapping("/music/{id}")
    @ApiOperation("根据音乐id查询详情")
    public Result<MusicVO> getByMusicId(@PathVariable Long id){
        log.info("根据音乐id查询详情：{}", id);
        MusicVO musicVO = auditService.getByMusicId(id);
        return Result.success(musicVO);
    }

    @GetMapping("/album/{id}")
    @ApiOperation("根据专辑id查询详情")
    public Result<AlbumsVO> getByAlbumId(@PathVariable Long id){
        log.info("根据专辑id查询详情：{}", id);
        AlbumsVO albumsVO = auditService.getByAlbumId(id);
        return Result.success(albumsVO);
    }

    @PutMapping("/approve")
    @ApiOperation("专辑、音乐审核通过")
    public Result<String> approve(@RequestBody AuditDTO auditDTO) {
        String type = auditDTO.getResourceType();
        Long id = auditDTO.getId();
        switch (type) {
            case "音乐":
                log.info("音乐审核通过：{}", id);
                musicService.updateApproveMusic(id);
                break;
            case "专辑":
                log.info("专辑审核通过：{}", id);
                albumsService.updateApproveAlbum(id);
                break;
            default:
                throw new IncorrectFileTypeException(MessageConstant.INCORRECT_FILE_TYPE);
        }
        return Result.success();
    }

    @PutMapping("/reject")
    @ApiOperation("专辑、音乐审核拒绝")
    public Result<String> reject(@RequestBody AuditDTO auditDTO) {
        String type = auditDTO.getResourceType();
        switch (type) {
            case "音乐":
                log.info("音乐审核拒绝：{}", auditDTO);
                musicService.updateRejectMusic(auditDTO);
                break;
            case "专辑":
                log.info("专辑审核拒绝：{}", auditDTO);
                albumsService.updateRejectAlbum(auditDTO);
                break;
            default:
                throw new IncorrectFileTypeException(MessageConstant.INCORRECT_FILE_TYPE);
        }
        return Result.success();
    }
}
