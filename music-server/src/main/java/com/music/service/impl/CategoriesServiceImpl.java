package com.music.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.music.constant.MessageConstant;
import com.music.dto.CategoriesDTO;
import com.music.dto.CategoriesPageQueryDTO;
import com.music.entity.Categories;
import com.music.entity.MusicCategories;
import com.music.exception.MusicAndCategoryException;
import com.music.mapper.CategoriesMapper;
import com.music.mapper.MusicCategoriesMapper;
import com.music.result.PageResult;
import com.music.service.CategoriesService;
import com.music.vo.CategoriesVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoriesServiceImpl implements CategoriesService {

    @Autowired
    private CategoriesMapper categoriesMapper;
    @Autowired
    private MusicCategoriesMapper musicCategoriesMapper;

    @Override
    public void save(CategoriesDTO categoriesDTO) {
        Categories categories = new Categories();
        BeanUtils.copyProperties(categoriesDTO,categories);
        categoriesMapper.save(categories);
    }

    @Override
    public PageResult page(CategoriesPageQueryDTO categoriesPageQueryDTO) {
        PageHelper.startPage(categoriesPageQueryDTO.getPage(),categoriesPageQueryDTO.getPageSize());
        Page<CategoriesVO> page = categoriesMapper.pageQuery(categoriesPageQueryDTO);
        return new PageResult(page.getTotal(), page.getResult());
    }

    @Transactional
    @Override
    public void delete(Long id) {
        MusicCategories musicCategories1 = musicCategoriesMapper.getByCategoryId(id);
        if (musicCategories1 != null){
            throw new MusicAndCategoryException(MessageConstant.MUSIC_EXIST);
        }
        categoriesMapper.deleteById(id);
    }

    @Override
    public void update(CategoriesDTO categoriesDTO) {
        Categories categories = new Categories();
        BeanUtils.copyProperties(categoriesDTO,categories);
        categoriesMapper.update(categories);
    }
}
