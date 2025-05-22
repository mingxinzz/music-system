package com.music.mapper;

import com.github.pagehelper.Page;
import com.music.annotation.AutoFill;
import com.music.dto.AlbumsPageQueryDTO;
import com.music.entity.Albums;
import com.music.enumeration.OperationType;
import com.music.vo.AlbumsVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface AlbumsMapper {


    Page<AlbumsVO> pageQuery(AlbumsPageQueryDTO albumsPageQueryDTO);

    @Insert("insert into albums (artist_id, title, release_date, introduction, cover_image_path, status, rejection_reason, create_time, update_time, create_user, update_user) " +
            "values " +
            "(#{artistId},#{title},#{releaseDate},#{introduction},#{coverImagePath},#{status},#{rejectionReason},#{createTime},#{updateTime},#{createUser},#{updateUser})")
    @AutoFill(value = OperationType.INSERT)
    void save(Albums albums);

    void deleteByIds(List<Long> ids);

    @AutoFill(value = OperationType.UPDATE)
    void update(Albums albums);

    AlbumsVO getByAlbumId(Long id);

    @Update("update albums set status = 1 where id = #{id}")
    void updateApprove(Long id);

    @Update("update albums set status = 2 , rejection_reason = #{rejectionReason} where id = #{id}")
    void updateReject(Long id, String rejectionReason);

}
