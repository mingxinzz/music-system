package com.music.mapper;

import com.github.pagehelper.Page;
import com.music.dto.AuditPageQueryDTO;
import com.music.vo.AuditVO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AuditMapper {

    Page<AuditVO> pageQuery(AuditPageQueryDTO auditPageQueryDTO);

}
