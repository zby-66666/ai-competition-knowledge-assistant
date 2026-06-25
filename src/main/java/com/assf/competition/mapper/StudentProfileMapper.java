package com.assf.competition.mapper;

import com.assf.competition.domain.entity.StudentProfile;
import com.assf.competition.domain.vo.StudentProfileVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface StudentProfileMapper extends BaseMapper<StudentProfile> {
    
    IPage<StudentProfileVO> selectStudentPage(Page<StudentProfileVO> page,
                                               @Param("college") String college,
                                               @Param("studentNo") String studentNo,
                                               @Param("name") String name);
    
    StudentProfileVO selectStudentByUserId(@Param("userId") Long userId);

    StudentProfileVO selectStudentByStudentNo(@Param("studentNo") String studentNo);
}
