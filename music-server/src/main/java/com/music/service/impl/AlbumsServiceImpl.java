package com.music.service.impl;


import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.music.dto.AlbumsDTO;
import com.music.dto.AlbumsPageQueryDTO;
import com.music.dto.AuditDTO;
import com.music.entity.Albums;
import com.music.mapper.AlbumsMapper;
import com.music.result.PageResult;
import com.music.service.AlbumsService;
import com.music.vo.AlbumsVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlbumsServiceImpl implements AlbumsService {

    @Autowired
    private AlbumsMapper albumsMapper;

    @Override
    public void save(AlbumsDTO albumsDTO) {
        Albums albums = new Albums();
        BeanUtils.copyProperties(albumsDTO,albums);
        albumsMapper.save(albums);
    }

    @Override
    public PageResult page(AlbumsPageQueryDTO albumsPageQueryDTO) {
        PageHelper.startPage(albumsPageQueryDTO.getPage(),albumsPageQueryDTO.getPageSize());
        Page<AlbumsVO> page = albumsMapper.pageQuery(albumsPageQueryDTO);
        return new PageResult(page.getTotal(), page.getResult());
    }

    @Override
    public void deleteBatch(List<Long> ids) {
        albumsMapper.deleteByIds(ids);
    }

    @Override
    public void update(AlbumsDTO albumsDTO) {
        Albums albums = new Albums();
        BeanUtils.copyProperties(albumsDTO,albums);
        albumsMapper.update(albums);
    }

    @Override
    public void updateApproveAlbum(Long id) {
        albumsMapper.updateApprove(id);
    }

    @Override
    public void updateRejectAlbum(AuditDTO auditDTO) {
        Long id = auditDTO.getId();
        String rejectionReason = auditDTO.getRejectionReason();
        albumsMapper.updateReject(id,rejectionReason);
    }

}
