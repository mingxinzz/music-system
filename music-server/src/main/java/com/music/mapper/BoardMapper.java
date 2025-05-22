package com.music.mapper;

import com.music.vo.NumBoardVO;
import com.music.vo.TopBoardVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface BoardMapper {

    @Select("select * from Nums")
    NumBoardVO getNums();

    List<TopBoardVO> getTop();
}
