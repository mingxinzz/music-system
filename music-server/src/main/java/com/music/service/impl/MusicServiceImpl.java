package com.music.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.music.constant.MessageConstant;
import com.music.dto.AuditDTO;
import com.music.dto.MusicDTO;
import com.music.dto.MusicPageQueryDTO;
import com.music.entity.Music;
import com.music.entity.MusicCategories;
import com.music.exception.MusicAndCategoryException;
import com.music.mapper.MusicCategoriesMapper;
import com.music.mapper.MusicMapper;
import com.music.result.PageResult;
import com.music.service.MusicService;
import com.music.vo.MusicVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class MusicServiceImpl implements MusicService {

    @Autowired
    private MusicMapper musicMapper;
    @Autowired
    private MusicCategoriesMapper musicCategoriesMapper;

    @Transactional
    @Override
    public void save(MusicDTO musicDTO) {
        Music music = new Music();
        BeanUtils.copyProperties(musicDTO,music);
        musicMapper.save(music);

        Long mId = music.getId();
        Long cId = musicDTO.getCategoryId();
        if (mId == null){
            throw new MusicAndCategoryException(MessageConstant.MUSIC_ID_IS_NULL);
        }
        if (cId == null){
            throw new MusicAndCategoryException(MessageConstant.CATEGORY_ID_IS_NULL);
        }
        MusicCategories musicCategories = new MusicCategories();
        musicCategories.setMusicId(mId);
        musicCategories.setCategoryId(cId);
        musicCategoriesMapper.saveMC(musicCategories);
    }

    @Override
    public PageResult page(MusicPageQueryDTO musicPageQueryDTO) {
        PageHelper.startPage(musicPageQueryDTO.getPage(),musicPageQueryDTO.getPageSize());
        Page<MusicVO> page = musicMapper.pageQuery(musicPageQueryDTO);
        return new PageResult(page.getTotal(), page.getResult());
    }


    @Override
    public void deleteBatch(List<Long> ids) {
        musicMapper.deleteByIds(ids);
    }

    @Transactional
    @Override
    public void update(MusicDTO musicDTO) {
        Music music = new Music();
        BeanUtils.copyProperties(musicDTO,music);
        musicMapper.update(music);

        Long mId = musicDTO.getId();
        Long cId = musicDTO.getCategoryId();
        if (mId == null){
            throw new MusicAndCategoryException(MessageConstant.MUSIC_ID_IS_NULL);
        }
        if (cId == null){
            throw new MusicAndCategoryException(MessageConstant.CATEGORY_ID_IS_NULL);
        }
        musicCategoriesMapper.deleteByMusicId(mId);
        MusicCategories musicCategories = new MusicCategories();
        musicCategories.setMusicId(mId);
        musicCategories.setCategoryId(cId);
        musicCategoriesMapper.saveMC(musicCategories);

    }

    @Override
    public void updateApproveMusic(Long id) {
        musicMapper.updateApprove(id);
    }

    @Transactional
    @Override
    public void updateRejectMusic(AuditDTO auditDTO) {
        Long id = auditDTO.getId();
        String rejectionReason = auditDTO.getRejectionReason();
        musicMapper.updateReject(id,rejectionReason);
    }
}
