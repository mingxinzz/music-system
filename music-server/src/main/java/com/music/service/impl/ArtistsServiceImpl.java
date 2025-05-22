package com.music.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.music.dto.ArtistsDTO;
import com.music.dto.ArtistsPageQueryDTO;
import com.music.entity.Artists;
import com.music.mapper.ArtistsMapper;
import com.music.result.PageResult;
import com.music.service.ArtistsService;
import com.music.vo.ArtistsVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArtistsServiceImpl implements ArtistsService {

    @Autowired
    private ArtistsMapper artistsMapper;

    @Override
    public void save(ArtistsDTO artistsDTO) {
        Artists artists = new Artists();
        BeanUtils.copyProperties(artistsDTO,artists);
        artistsMapper.save(artists);
    }

    @Override
    public PageResult page(ArtistsPageQueryDTO artistsPageQueryDTO) {
        PageHelper.startPage(artistsPageQueryDTO.getPage(),artistsPageQueryDTO.getPageSize());
        Page<ArtistsVO> page = artistsMapper.pageQuery(artistsPageQueryDTO);
        return new PageResult(page.getTotal(), page.getResult());
    }

    @Override
    public void deleteBatch(List<Long> ids) {
        artistsMapper.deleteByIds(ids);
    }

    @Override
    public void update(ArtistsDTO artistsDTO) {
        Artists artists = new Artists();
        BeanUtils.copyProperties(artistsDTO,artists);
        artistsMapper.update(artists);
    }
}
