package com.music.service;

import com.music.dto.CategoriesDTO;
import com.music.dto.CategoriesPageQueryDTO;
import com.music.result.PageResult;

import java.util.List;

public interface CategoriesService {

    void save(CategoriesDTO categoriesDTO);

    PageResult page(CategoriesPageQueryDTO categoriesPageQueryDTO);

    void delete(Long id);

    void update(CategoriesDTO categoriesDTO);
}
