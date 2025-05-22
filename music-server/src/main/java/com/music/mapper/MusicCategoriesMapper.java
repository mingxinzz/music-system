package com.music.mapper;

import com.music.entity.MusicCategories;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface MusicCategoriesMapper {


    @Delete("delete from music_categories where music_id = #{mId}")
    void deleteByMusicId(Long mId);

    @Insert("insert into music_categories (music_id, category_id) values (#{musicId},#{categoryId})")
    void saveMC(MusicCategories musicCategories);

    @Select("select * from music_categories where category_id = #{id} LIMIT 1")
    MusicCategories getByCategoryId(Long id);
}
