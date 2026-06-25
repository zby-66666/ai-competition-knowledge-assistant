package com.assf.competition.controller;

import com.assf.competition.common.PageResult;
import com.assf.competition.common.Result;
import com.assf.competition.domain.dto.ReviewDTO;
import com.assf.competition.domain.dto.TeacherProfileDTO;
import com.assf.competition.domain.vo.CompetitionYearOptionVO;
import com.assf.competition.domain.vo.ReviewerCompetitionYearVO;
import com.assf.competition.domain.vo.SubmissionVO;
import com.assf.competition.domain.vo.TeacherProfileVO;
import com.assf.competition.security.SecurityUtils;
import com.assf.competition.service.CompetitionYearService;
import com.assf.competition.service.ExportService;
import com.assf.competition.service.SubmissionService;
import com.assf.competition.service.TeacherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Tag(name = "审核端-审核管理")
@RestController
@RequestMapping("/api/reviewer")
@RequiredArgsConstructor
public class ReviewerController {

    private final CompetitionYearService competitionYearService;
    private final SubmissionService submissionService;
    private final ExportService exportService;
    private final TeacherService teacherService;

    @Operation(summary = "获取我的个人信息")
    @GetMapping("/profile")
    public Result<TeacherProfileVO> getMyProfile() {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(teacherService.getMyProfile(userId));
    }

    @Operation(summary = "更新我的个人信息")
    @PutMapping("/profile")
    public Result<Void> updateMyProfile(@Valid @RequestBody TeacherProfileDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        teacherService.updateMyProfile(userId, dto);
        return Result.success();
    }

    @Operation(summary = "我负责审核的年度竞赛列表（带统计）")
    @GetMapping("/competition-years")
    public Result<List<ReviewerCompetitionYearVO>> getMyCompetitionYears() {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(competitionYearService.getByReviewTeacherWithStats(userId));
    }

    @Operation(summary = "我负责的比赛下拉选项（用于导出多选）")
    @GetMapping("/competition-years/options")
    public Result<List<CompetitionYearOptionVO>> getCompetitionYearOptions() {
        return Result.success(exportService.getReviewerCompetitionYearOptions());
    }

    @Operation(summary = "待审/已审申报列表")
    @GetMapping("/submissions")
    public Result<PageResult<SubmissionVO>> getSubmissions(
            @Parameter(description = "状态：1已提交/2已通过/3已驳回") @RequestParam(required = false) Integer status,
            @Parameter(description = "年度") @RequestParam(required = false) Integer year,
            @Parameter(description = "竞赛年度ID") @RequestParam(required = false) Long competitionYearId,
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") int current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size) {
        return Result.success(PageResult.of(
                submissionService.getReviewerSubmissions(current, size, status, year, competitionYearId)));
    }

    @Operation(summary = "导出Excel")
    @GetMapping("/submissions/export")
    public void exportSubmissions(
            HttpServletResponse response,
            @Parameter(description = "竞赛年度ID列表，逗号分隔") @RequestParam String competitionYearIds,
            @Parameter(description = "状态：2已通过(默认)/1已提交/3已驳回，不传或all表示全部") @RequestParam(required = false) String status,
            @Parameter(description = "关键词：学生姓名/学号/作品名") @RequestParam(required = false) String keyword)
            throws IOException {
        // 解析 competitionYearIds
        List<Long> ids = Arrays.stream(competitionYearIds.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toList());

        // 解析状态参数
        Integer statusInt = null;
        if (status != null && !status.isEmpty() && !"all".equalsIgnoreCase(status)) {
            statusInt = Integer.parseInt(status);
        } else if (status == null) {
            statusInt = 2; // 默认导出已通过
        }

        exportService.exportSubmissions(response, ids, statusInt, keyword);
    }

    @Operation(summary = "申报详情")
    @GetMapping("/submissions/{id}")
    public Result<SubmissionVO> getSubmissionDetail(@PathVariable Long id) {
        return Result.success(submissionService.getSubmissionDetail(id));
    }

    @Operation(summary = "通过申报")
    @PostMapping("/submissions/{id}/approve")
    public Result<Void> approveSubmission(@PathVariable Long id, @RequestBody(required = false) ReviewDTO dto) {
        submissionService.approveSubmission(id, dto != null ? dto.getComment() : null);
        return Result.success();
    }

    @Operation(summary = "驳回申报")
    @PostMapping("/submissions/{id}/reject")
    public Result<Void> rejectSubmission(@PathVariable Long id, @RequestBody(required = false) ReviewDTO dto) {
        submissionService.rejectSubmission(id, dto != null ? dto.getComment() : null);
        return Result.success();
    }
}
