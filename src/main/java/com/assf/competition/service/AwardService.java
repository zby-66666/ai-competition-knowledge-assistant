package com.assf.competition.service;

import com.assf.competition.common.PageResult;
import com.assf.competition.common.enums.SubmissionStatus;
import com.assf.competition.domain.dto.AwardQueryDTO;
import com.assf.competition.domain.vo.AwardSummaryVO;
import com.assf.competition.domain.vo.CollegeCompetitionStatVO;
import com.assf.competition.domain.vo.LevelTrendVO;
import com.assf.competition.domain.vo.StatVO;
import com.assf.competition.domain.vo.StudentAwardDetailVO;
import com.assf.competition.domain.vo.StudentRankingVO;
import com.assf.competition.mapper.AwardSubmissionMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AwardService {
    
    private final AwardSubmissionMapper submissionMapper;
    
    public PageResult<AwardSummaryVO> getAwardSummaryPage(AwardQueryDTO query) {
        Page<AwardSummaryVO> page = new Page<>(query.getCurrent(), query.getSize());
        var result = submissionMapper.selectAwardSummaryPage(page, query);
        result.getRecords().forEach(this::fillStatusDesc);
        return PageResult.of(result);
    }
    
    public List<AwardSummaryVO> getAwardSummaryList(AwardQueryDTO query) {
        List<AwardSummaryVO> list = submissionMapper.selectAwardSummaryList(query);
        list.forEach(this::fillStatusDesc);
        return list;
    }
    
    public List<StatVO> statByCollege(Integer year) {
        return submissionMapper.statByCollege(year);
    }
    
    public List<StatVO> statByYear() {
        return submissionMapper.statByYear();
    }
    
    public List<StatVO> statByLevel(Integer year) {
        return submissionMapper.statByLevel(year);
    }
    
    public List<StatVO> statAmountByCollege(Integer year) {
        return submissionMapper.statAmountByCollege(year);
    }

    public List<StatVO> statByMajor(Integer year, String college) {
        return submissionMapper.statByMajor(year, college);
    }

    public List<LevelTrendVO> statLevelTrend(String college) {
        return submissionMapper.statLevelTrend(college);
    }

    public List<CollegeCompetitionStatVO> statCollegeCompetitionOverview(String college, Integer year) {
        return submissionMapper.statCollegeCompetitionOverview(college, year);
    }

    public List<StudentRankingVO> statStudentRanking(Integer year, String college, String major) {
        return submissionMapper.statStudentRanking(year, college, major);
    }

    public List<StudentAwardDetailVO> getStudentAwardDetails(Long studentUserId, Integer year, Integer startYear, Integer endYear) {
        return submissionMapper.selectStudentAwardDetails(studentUserId, year, startYear, endYear);
    }
    
    private void fillStatusDesc(AwardSummaryVO vo) {
        if (vo.getStatus() != null) {
            SubmissionStatus status = SubmissionStatus.fromCode(vo.getStatus());
            vo.setStatusDesc(status != null ? status.getDesc() : "未知");
        }
    }
}
