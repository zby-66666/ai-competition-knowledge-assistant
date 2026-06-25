package com.assf.competition.controller;

import com.assf.competition.common.Result;
import com.assf.competition.domain.vo.CollegeVO;
import com.assf.competition.domain.vo.GuidanceTeacherVO;
import com.assf.competition.service.AcademicService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "公共-学院专业接口")
@RestController
@RequestMapping("/api/academics")
@RequiredArgsConstructor
public class AcademicController {

    private final AcademicService academicService;

    @Operation(summary = "获取学院-专业树")
    @GetMapping("/tree")
    public Result<List<CollegeVO>> getCollegeTree() {
        return Result.success(academicService.getCollegeTree(false));
    }

    @Operation(summary = "获取指导教师列表")
    @GetMapping("/guidance-teachers")
    public Result<List<GuidanceTeacherVO>> getGuidanceTeachers() {
        return Result.success(academicService.getGuidanceTeachers(false));
    }
}
