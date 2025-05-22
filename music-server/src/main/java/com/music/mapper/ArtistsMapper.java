package com.music.mapper;

import com.github.pagehelper.Page;
import com.music.annotation.AutoFill;
import com.music.dto.ArtistsDTO;
import com.music.dto.ArtistsPageQueryDTO;
import com.music.entity.Artists;
import com.music.enumeration.OperationType;
import com.music.vo.ArtistsVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ArtistsMapper {

    @Insert("insert into artists (name, gender, birth_date, introduction, create_time, update_time, create_user, update_user) " +
            "values " +
            "(#{name},#{gender},#{birthDate},#{introduction},#{createTime},#{updateTime},#{createUser},#{updateUser})")
    @AutoFill(value = OperationType.INSERT)
    void save(Artists artists);

    Page<ArtistsVO> pageQuery(ArtistsPageQueryDTO artistsPageQueryDTO);

    void deleteByIds(List<Long> ids);

    @AutoFill(value = OperationType.UPDATE)
    void update(Artists artists);
}
