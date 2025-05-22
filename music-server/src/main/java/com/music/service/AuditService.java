package com.music.service;

import com.music.dto.AuditPageQueryDTO;
import com.music.result.PageResult;
import com.music.vo.AlbumsVO;
import com.music.vo.MusicVO;

public interface AuditService {
    PageResult page(AuditPageQueryDTO auditPageQueryDTO);

    MusicVO getByMusicId(Long id);

    AlbumsVO getByAlbumId(Long id);
}
