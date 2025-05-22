package com.music.service;


import com.music.dto.AlbumsDTO;
import com.music.dto.AlbumsPageQueryDTO;
import com.music.dto.AuditDTO;
import com.music.result.PageResult;

import java.util.List;

public interface AlbumsService {

    void save(AlbumsDTO albumsDTO);

    PageResult page(AlbumsPageQueryDTO albumsPageQueryDTO);

    void deleteBatch(List<Long> ids);

    void update(AlbumsDTO albumsDTO);

    void updateApproveAlbum(Long approveDTO);

    void updateRejectAlbum(AuditDTO auditDTO);
}
