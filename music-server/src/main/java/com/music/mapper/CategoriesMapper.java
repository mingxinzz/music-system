package com.music.mapper;

import com.github.pagehelper.Page;
import com.music.annotation.AutoFill;
import com.music.dto.CategoriesDTO;
import com.music.dto.CategoriesPageQueryDTO;
import com.music.dto.MusicDTO;
import com.music.dto.MusicPageQueryDTO;
import com.music.entity.Categories;
import com.music.enumeration.OperationType;
import com.music.vo.CategoriesVO;
import com.music.vo.MusicVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CategoriesMapper {

    @Insert("insert into categories (category_name, introduction, create_time, update_time, create_user, update_user) " +
            "values " +
            "(#{categoryName},#{introduction},#{createTime},#{updateTime},#{createUser},#{updateUser})")
    @AutoFill(value = OperationType.INSERT)
    void save(Categories categories);

    @Select("select * from categories")
    Page<CategoriesVO> pageQuery(CategoriesPageQueryDTO categoriesPageQueryDTO);

    @Delete("delete from categories where id = #{id}")
    void deleteById(Long id);

    @AutoFill(value = OperationType.UPDATE)
    void update(Categories categories);
}
