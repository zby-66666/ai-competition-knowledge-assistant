package com.assf.competition.mapper;

import com.assf.competition.domain.dto.AwardQueryDTO;
import com.assf.competition.domain.entity.AwardSubmission;
import com.assf.competition.domain.vo.AwardSummaryVO;
import com.assf.competition.domain.vo.ExportSubmissionVO;
import com.assf.competition.domain.vo.LevelTrendVO;
import com.assf.competition.domain.vo.StatVO;
import com.assf.competition.domain.vo.StudentAwardDetailVO;
import com.assf.competition.domain.vo.StudentRankingVO;
import com.assf.competition.domain.vo.CollegeCompetitionStatVO;
import com.assf.competition.domain.vo.SubmissionVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AwardSubmissionMapper extends BaseMapper<AwardSubmission> {
    
    IPage<AwardSummaryVO> selectAwardSummaryPage(Page<AwardSummaryVO> page, @Param("query") AwardQueryDTO query);
    
    List<AwardSummaryVO> selectAwardSummaryList(@Param("query") AwardQueryDTO query);
    
    List<SubmissionVO> selectByLeaderUserId(@Param("leaderUserId") Long leaderUserId);
    
    SubmissionVO selectSubmissionDetail(@Param("id") Long id);
    
    IPage<SubmissionVO> selectReviewerSubmissions(Page<SubmissionVO> page,
                                                   @Param("reviewTeacherUserId") Long reviewTeacherUserId,
                                                   @Param("status") Integer status,
                                                   @Param("year") Integer year,
                                                   @Param("competitionYearId") Long competitionYearId);
    
    List<StatVO> statByCollege(@Param("year") Integer year);
    
    List<StatVO> statByYear();
    
    List<StatVO> statByLevel(@Param("year") Integer year);
    
    List<StatVO> statAmountByCollege(@Param("year") Integer year);

    List<StatVO> statByMajor(@Param("year") Integer year, @Param("college") String college);

    List<LevelTrendVO> statLevelTrend(@Param("college") String college);

    List<CollegeCompetitionStatVO> statCollegeCompetitionOverview(@Param("college") String college,
                                                                  @Param("year") Integer year);

    List<StudentRankingVO> statStudentRanking(@Param("year") Integer year,
                                              @Param("college") String college,
                                              @Param("major") String major);

    List<StudentAwardDetailVO> selectStudentAwardDetails(@Param("studentUserId") Long studentUserId,
                                                         @Param("year") Integer year,
                                                         @Param("startYear") Integer startYear,
                                                         @Param("endYear") Integer endYear);

    IPage<SubmissionVO> selectExternalAuditSubmissions(Page<SubmissionVO> page,
                                                       @Param("auditStatus") Integer auditStatus,
                                                       @Param("keyword") String keyword);
    
    /**
     * 导出查询：按竞赛年度ID列表和状态查询申报数据
     */
    List<ExportSubmissionVO> selectForExport(@Param("competitionYearIds") List<Long> competitionYearIds,
                                              @Param("status") Integer status,
                                              @Param("keyword") String keyword);
}
