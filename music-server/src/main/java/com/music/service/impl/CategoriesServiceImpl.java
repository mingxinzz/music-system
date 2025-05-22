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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class CategoriesServiceImpl implements CategoriesService {

    @Autowired
    private CategoriesMapper categoriesMapper;
    @Autowired
    private MusicCategoriesMapper musicCategoriesMapper;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String CACHE_KEY_PREFIX = "categories:";
    private static final String CACHE_PAGE_KEY = "categories:page:";
    private static final long CACHE_EXPIRE_TIME = 60 * 60; // 1小时

    @Override
    public void save(CategoriesDTO categoriesDTO) {
        Categories categories = new Categories();
        BeanUtils.copyProperties(categoriesDTO, categories);
        categoriesMapper.save(categories);

        // 清除分类列表缓存
        clearPageCache();
    }

    @Override
    public PageResult page(CategoriesPageQueryDTO queryDTO) {
        // 生成缓存键
        String cacheKey = generatePageCacheKey(queryDTO);

        // 尝试从缓存获取
        PageResult cachedResult = (PageResult) redisTemplate.opsForValue().get(cacheKey);
        if (cachedResult != null) {
            log.info("命中分类分页缓存: {}", cacheKey);
            return cachedResult;
        }

        // 缓存未命中，查询数据库
        PageHelper.startPage(queryDTO.getPage(), queryDTO.getPageSize());
        Page<CategoriesVO> page = categoriesMapper.pageQuery(queryDTO);
        cachedResult = new PageResult(page.getTotal(), page.getResult());

        // 存入缓存
        redisTemplate.opsForValue().set(cacheKey, cachedResult, CACHE_EXPIRE_TIME, TimeUnit.SECONDS);

        return cachedResult;
    }

    @Transactional
    @Override
    public void delete(Long id) {
        MusicCategories musicCategories1 = musicCategoriesMapper.getByCategoryId(id);
        if (musicCategories1 != null) {
            throw new MusicAndCategoryException(MessageConstant.MUSIC_EXIST);
        }

        // 删除前清除该分类的缓存
        clearCategoryCache(id);

        categoriesMapper.deleteById(id);

        // 清除分类列表缓存
        clearPageCache();
    }

    @Override
    public void update(CategoriesDTO categoriesDTO) {
        Categories categories = new Categories();
        BeanUtils.copyProperties(categoriesDTO, categories);

        // 更新前清除该分类的缓存
        clearCategoryCache(categoriesDTO.getId());

        categoriesMapper.update(categories);

        // 清除分类列表缓存
        clearPageCache();
    }

    // 生成分页缓存键
    private String generatePageCacheKey(CategoriesPageQueryDTO queryDTO) {
        StringBuilder keyBuilder = new StringBuilder(CACHE_PAGE_KEY);
        keyBuilder.append("page=").append(queryDTO.getPage())
                .append(":size=").append(queryDTO.getPageSize());

        if (queryDTO.getCategoryName() != null) {
            keyBuilder.append(":name=").append(queryDTO.getCategoryName());
        }

        return keyBuilder.toString();
    }

    // 清除单个分类缓存
    private void clearCategoryCache(Long id) {
        if (id != null) {
            String cacheKey = CACHE_KEY_PREFIX + id;
            redisTemplate.delete(cacheKey);
            log.info("清除分类缓存: {}", cacheKey);
        }
    }

    // 清除分页列表缓存
    private void clearPageCache() {
        Set<String> keys = redisTemplate.keys(CACHE_PAGE_KEY + "*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
            log.info("清除分类分页缓存，共 {} 条", keys.size());
        }
    }
}
