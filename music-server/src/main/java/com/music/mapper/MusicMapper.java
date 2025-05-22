package com.music.mapper;

import com.github.pagehelper.Page;
import com.music.annotation.AutoFill;
import com.music.dto.MusicPageQueryDTO;
import com.music.entity.Music;
import com.music.enumeration.OperationType;
import com.music.vo.MusicVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface MusicMapper {


    @AutoFill(value = OperationType.INSERT)
    void save(Music music);

    Page<MusicVO> pageQuery(MusicPageQueryDTO musicPageQueryDTO);

    void deleteByIds(List<Long> ids);

    @AutoFill(value = OperationType.UPDATE)
    void update(Music music);

    MusicVO getByMusicId(Long id);

    @Update("update music set status = 1 where id = #{id}")
    void updateApprove(Long id);
    
    @Update("update music set status = 2 , rejection_reason = #{rejectionReason} where id = #{id}")
    void updateReject(Long id, String rejectionReason);
}
