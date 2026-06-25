package com.assf.competition.mapper;

import com.assf.competition.domain.entity.TeacherProfile;
import com.assf.competition.domain.vo.TeacherProfileVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TeacherProfileMapper extends BaseMapper<TeacherProfile> {
    
    IPage<TeacherProfileVO> selectTeacherPage(Page<TeacherProfileVO> page,
                                               @Param("college") String college,
                                               @Param("teacherNo") String teacherNo,
                                               @Param("name") String name);
    
    TeacherProfileVO selectTeacherByUserId(@Param("userId") Long userId);
}
