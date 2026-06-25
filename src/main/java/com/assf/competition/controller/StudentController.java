package com.assf.competition.controller;

import com.assf.competition.common.Result;
import com.assf.competition.domain.dto.StudentProfileDTO;
import com.assf.competition.domain.dto.SubmissionDTO;
import com.assf.competition.domain.vo.CompetitionYearVO;
import com.assf.competition.domain.vo.StudentProfileVO;
import com.assf.competition.domain.vo.SubmissionVO;
import com.assf.competition.security.SecurityUtils;
import com.assf.competition.service.CompetitionYearService;
import com.assf.competition.service.StudentService;
import com.assf.competition.service.SubmissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "学生端-申报管理")
@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentController {
    
    private final CompetitionYearService competitionYearService;
    private final SubmissionService submissionService;
    private final StudentService studentService;
    
    // ========== 个人信息管理 ==========
    
    @Operation(summary = "获取我的个人信息")
    @GetMapping("/profile")
    public Result<StudentProfileVO> getMyProfile() {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(studentService.getMyProfile(userId));
    }
    
    @Operation(summary = "更新我的个人信息")
    @PutMapping("/profile")
    public Result<Void> updateMyProfile(@Valid @RequestBody StudentProfileDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        studentService.updateMyProfile(userId, dto);
        return Result.success();
    }

    @Operation(summary = "根据学号查询团队成员")
    @GetMapping("/member/lookup")
    public Result<StudentProfileVO> lookupMember(@RequestParam String studentNo) {
        return Result.success(studentService.getStudentByStudentNo(studentNo));
    }
    
    // ========== 竞赛与申报 ==========
    
    @Operation(summary = "获取可申报竞赛列表")
    @GetMapping("/competition-years")
    public Result<List<CompetitionYearVO>> getOpenCompetitionYears(
            @Parameter(description = "年度") @RequestParam(required = false) Integer year) {
        return Result.success(competitionYearService.getOpenCompetitionYears(year));
    }
    
    @Operation(summary = "新建申报草稿")
    @PostMapping("/submissions")
    public Result<Long> createSubmission(@Valid @RequestBody SubmissionDTO dto) {
        return Result.success(submissionService.createSubmission(dto));
    }
    
    @Operation(summary = "编辑申报草稿")
    @PutMapping("/submissions/{id}")
    public Result<Void> updateSubmission(@PathVariable Long id, @Valid @RequestBody SubmissionDTO dto) {
        submissionService.updateSubmission(id, dto);
        return Result.success();
    }
    
    @Operation(summary = "提交申报")
    @PostMapping("/submissions/{id}/submit")
    public Result<Void> submitSubmission(@PathVariable Long id) {
        submissionService.submitSubmission(id);
        return Result.success();
    }
    
    @Operation(summary = "我的申报列表")
    @GetMapping("/submissions")
    public Result<List<SubmissionVO>> getMySubmissions() {
        return Result.success(submissionService.getMySubmissions());
    }
    
    @Operation(summary = "申报详情")
    @GetMapping("/submissions/{id}")
    public Result<SubmissionVO> getSubmissionDetail(@PathVariable Long id) {
        return Result.success(submissionService.getSubmissionDetail(id));
    }
    
    @Operation(summary = "删除草稿")
    @DeleteMapping("/submissions/{id}")
    public Result<Void> deleteSubmission(@PathVariable Long id) {
        submissionService.deleteSubmission(id);
        return Result.success();
    }
    
    @Operation(summary = "撤回申报")
    @PostMapping("/submissions/{id}/withdraw")
    public Result<Void> withdrawSubmission(@PathVariable Long id) {
        submissionService.withdrawSubmission(id);
        return Result.success();
    }
}
