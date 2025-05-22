package com.music.service;

import com.music.dto.ArtistsDTO;
import com.music.dto.ArtistsPageQueryDTO;
import com.music.result.PageResult;

import java.util.List;

public interface ArtistsService {

    void save(ArtistsDTO artistsDTO);

    PageResult page(ArtistsPageQueryDTO artistsPageQueryDTO);

    void deleteBatch(List<Long> ids);

    void update(ArtistsDTO artistsDTO);
}
