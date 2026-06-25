package com.assf.competition.mapper;

import com.assf.competition.domain.entity.CompetitionYear;
import com.assf.competition.domain.vo.CompetitionYearVO;
import com.assf.competition.domain.vo.ReviewerCompetitionYearVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CompetitionYearMapper extends BaseMapper<CompetitionYear> {
    
    IPage<CompetitionYearVO> selectCompetitionYearPage(Page<CompetitionYearVO> page,
                                                        @Param("competitionId") Long competitionId,
                                                        @Param("year") Integer year);
    
    CompetitionYearVO selectCompetitionYearById(@Param("id") Long id);
    
    List<CompetitionYearVO> selectOpenCompetitionYears(@Param("year") Integer year);
    
    List<CompetitionYearVO> selectByReviewTeacher(@Param("reviewTeacherUserId") Long reviewTeacherUserId);
    
    /**
     * 查询审核教师负责的竞赛年度（带统计数据）
     */
    List<ReviewerCompetitionYearVO> selectByReviewTeacherWithStats(@Param("reviewTeacherUserId") Long reviewTeacherUserId);
}
