package com.music.service;

import com.music.dto.*;
import com.music.result.PageResult;

import java.util.List;

public interface MusicService {

    void save(MusicDTO musicDTO);

    PageResult page(MusicPageQueryDTO musicPageQueryDTO);

    void deleteBatch(List<Long> ids);

    void update(MusicDTO musicDTO);

    void updateApproveMusic(Long id);

    void updateRejectMusic(AuditDTO auditDTO);
}
