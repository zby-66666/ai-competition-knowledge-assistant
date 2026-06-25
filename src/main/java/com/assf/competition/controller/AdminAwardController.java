package com.assf.competition.controller;

import com.assf.competition.common.PageResult;
import com.assf.competition.common.Result;
import com.assf.competition.domain.dto.AwardQueryDTO;
import com.assf.competition.domain.dto.ReviewDTO;
import com.assf.competition.domain.vo.AwardSummaryVO;
import com.assf.competition.domain.vo.CollegeCompetitionStatVO;
import com.assf.competition.domain.vo.LevelTrendVO;
import com.assf.competition.domain.vo.StatVO;
import com.assf.competition.domain.vo.StudentAwardDetailVO;
import com.assf.competition.domain.vo.StudentRankingVO;
import com.assf.competition.domain.vo.SubmissionVO;
import com.assf.competition.service.AwardService;
import com.assf.competition.service.ExportService;
import com.assf.competition.service.SubmissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "管理端-获奖汇总与统计")
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminAwardController {
    
    private final AwardService awardService;
    private final ExportService exportService;
    private final SubmissionService submissionService;
    
    @Operation(summary = "获奖汇总查询")
    @GetMapping("/awards")
    public Result<PageResult<AwardSummaryVO>> getAwardSummary(
            @Parameter(description = "年度") @RequestParam(required = false) Integer year,
            @Parameter(description = "学院") @RequestParam(required = false) String college,
            @Parameter(description = "竞赛ID") @RequestParam(required = false) Long competitionId,
            @Parameter(description = "获奖类别") @RequestParam(required = false) String awardCategory,
            @Parameter(description = "获奖等级") @RequestParam(required = false) String awardLevel,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size) {
        AwardQueryDTO query = new AwardQueryDTO();
        query.setYear(year);
        query.setCollege(college);
        query.setCompetitionId(competitionId);
        query.setAwardCategory(awardCategory);
        query.setAwardLevel(awardLevel);
        query.setStatus(status);
        query.setCurrent(current);
        query.setSize(size);
        return Result.success(awardService.getAwardSummaryPage(query));
    }
    
    @Operation(summary = "导出获奖汇总")
    @GetMapping("/awards/export")
    public void exportAwards(
            @Parameter(description = "年度") @RequestParam(required = false) Integer year,
            @Parameter(description = "学院") @RequestParam(required = false) String college,
            @Parameter(description = "竞赛ID") @RequestParam(required = false) Long competitionId,
            @Parameter(description = "获奖类别") @RequestParam(required = false) String awardCategory,
            @Parameter(description = "获奖等级") @RequestParam(required = false) String awardLevel,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status,
            HttpServletResponse response) {
        AwardQueryDTO query = new AwardQueryDTO();
        query.setYear(year);
        query.setCollege(college);
        query.setCompetitionId(competitionId);
        query.setAwardCategory(awardCategory);
        query.setAwardLevel(awardLevel);
        query.setStatus(status);
        exportService.exportAwards(query, response);
    }
    
    @Operation(summary = "按学院统计获奖数量")
    @GetMapping("/stats/byCollege")
    public Result<List<StatVO>> statByCollege(
            @Parameter(description = "年度") @RequestParam(required = false) Integer year) {
        return Result.success(awardService.statByCollege(year));
    }
    
    @Operation(summary = "多年度对比统计")
    @GetMapping("/stats/byYear")
    public Result<List<StatVO>> statByYear() {
        return Result.success(awardService.statByYear());
    }
    
    @Operation(summary = "按获奖等级统计")
    @GetMapping("/stats/byLevel")
    public Result<List<StatVO>> statByLevel(
            @Parameter(description = "年度") @RequestParam(required = false) Integer year) {
        return Result.success(awardService.statByLevel(year));
    }
    
    @Operation(summary = "各学院奖金总额统计")
    @GetMapping("/stats/amountByCollege")
    public Result<List<StatVO>> statAmountByCollege(
            @Parameter(description = "年度") @RequestParam(required = false) Integer year) {
        return Result.success(awardService.statAmountByCollege(year));
    }

    @Operation(summary = "按专业统计获奖数量")
    @GetMapping("/stats/byMajor")
    public Result<List<StatVO>> statByMajor(
            @Parameter(description = "年度") @RequestParam(required = false) Integer year,
            @Parameter(description = "学院") @RequestParam(required = false) String college) {
        return Result.success(awardService.statByMajor(year, college));
    }

    @Operation(summary = "历年等级分布趋势")
    @GetMapping("/stats/levelTrend")
    public Result<List<LevelTrendVO>> statLevelTrend(
            @Parameter(description = "学院") @RequestParam(required = false) String college) {
        return Result.success(awardService.statLevelTrend(college));
    }

    @Operation(summary = "学院全景统计（学院-学年-竞赛）")
    @GetMapping("/stats/collegeCompetitionOverview")
    public Result<List<CollegeCompetitionStatVO>> statCollegeCompetitionOverview(
            @Parameter(description = "学院") @RequestParam String college,
            @Parameter(description = "年度") @RequestParam(required = false) Integer year) {
        return Result.success(awardService.statCollegeCompetitionOverview(college, year));
    }

    @Operation(summary = "学生排名统计")
    @GetMapping("/stats/studentRanking")
    public Result<List<StudentRankingVO>> statStudentRanking(
            @Parameter(description = "年度") @RequestParam(required = false) Integer year,
            @Parameter(description = "学院") @RequestParam(required = false) String college,
            @Parameter(description = "专业") @RequestParam(required = false) String major) {
        return Result.success(awardService.statStudentRanking(year, college, major));
    }

    @Operation(summary = "学生获奖明细")
    @GetMapping("/stats/studentAwardDetails")
    public Result<List<StudentAwardDetailVO>> getStudentAwardDetails(
            @Parameter(description = "学生用户ID") @RequestParam Long studentUserId,
            @Parameter(description = "单学年") @RequestParam(required = false) Integer year,
            @Parameter(description = "起始学年") @RequestParam(required = false) Integer startYear,
            @Parameter(description = "结束学年") @RequestParam(required = false) Integer endYear) {
        return Result.success(awardService.getStudentAwardDetails(studentUserId, year, startYear, endYear));
    }

    @Operation(summary = "导出学生获奖明细")
    @GetMapping("/stats/studentAwardDetails/export")
    public void exportStudentAwardDetails(
            @Parameter(description = "学生用户ID") @RequestParam Long studentUserId,
            @Parameter(description = "单学年") @RequestParam(required = false) Integer year,
            @Parameter(description = "起始学年") @RequestParam(required = false) Integer startYear,
            @Parameter(description = "结束学年") @RequestParam(required = false) Integer endYear,
            HttpServletResponse response) {
        exportService.exportStudentAwardDetails(studentUserId, year, startYear, endYear, response);
    }

    @Operation(summary = "系统外奖项申报审核列表")
    @GetMapping("/external-submissions")
    public Result<PageResult<SubmissionVO>> getExternalSubmissions(
            @Parameter(description = "审核状态：1待审核/2已通过/3已驳回") @RequestParam(required = false) Integer auditStatus,
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(PageResult.of(
                submissionService.getExternalAuditSubmissions(current, size, auditStatus, keyword)));
    }

    @Operation(summary = "系统外奖项审核通过")
    @PostMapping("/external-submissions/{id}/approve")
    public Result<Void> approveExternalSubmission(@PathVariable Long id, @RequestBody(required = false) ReviewDTO dto) {
        submissionService.approveExternalSubmission(id, dto != null ? dto.getComment() : null);
        return Result.success();
    }

    @Operation(summary = "系统外奖项审核驳回")
    @PostMapping("/external-submissions/{id}/reject")
    public Result<Void> rejectExternalSubmission(@PathVariable Long id, @RequestBody(required = false) ReviewDTO dto) {
        submissionService.rejectExternalSubmission(id, dto != null ? dto.getComment() : null);
        return Result.success();
    }
}
