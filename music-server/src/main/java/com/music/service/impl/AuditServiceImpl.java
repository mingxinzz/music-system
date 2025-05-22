package com.music.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.music.dto.AuditPageQueryDTO;
import com.music.mapper.AlbumsMapper;
import com.music.mapper.AuditMapper;
import com.music.mapper.MusicMapper;
import com.music.result.PageResult;
import com.music.service.AuditService;
import com.music.vo.AlbumsVO;
import com.music.vo.AuditVO;
import com.music.vo.MusicVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuditServiceImpl implements AuditService {

    @Autowired
    private AuditMapper auditMapper;
    @Autowired
    private MusicMapper musicMapper;
    @Autowired
    private AlbumsMapper albumsMapper;

    @Override
    public PageResult page(AuditPageQueryDTO auditPageQueryDTO) {
        PageHelper.startPage(auditPageQueryDTO.getPage(),auditPageQueryDTO.getPageSize());
        Page<AuditVO> page = auditMapper.pageQuery(auditPageQueryDTO);
        return new PageResult(page.getTotal(), page.getResult());
    }

    @Override
    public MusicVO getByMusicId(Long id) {
        return musicMapper.getByMusicId(id);
    }

    @Override
    public AlbumsVO getByAlbumId(Long id) {
        return albumsMapper.getByAlbumId(id);
    }



}
