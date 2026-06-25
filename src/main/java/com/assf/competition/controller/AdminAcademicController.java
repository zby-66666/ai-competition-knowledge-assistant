package com.assf.competition.controller;

import com.assf.competition.common.Result;
import com.assf.competition.domain.dto.CollegeDTO;
import com.assf.competition.domain.dto.GuidanceTeacherDTO;
import com.assf.competition.domain.dto.MajorDTO;
import com.assf.competition.domain.vo.CollegeVO;
import com.assf.competition.domain.vo.GuidanceTeacherVO;
import com.assf.competition.service.AcademicService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "管理端-学院专业管理")
@RestController
@RequestMapping("/api/admin/academics")
@RequiredArgsConstructor
public class AdminAcademicController {

    private final AcademicService academicService;

    @Operation(summary = "获取学院-专业树（管理端）")
    @GetMapping("/tree")
    public Result<List<CollegeVO>> getCollegeTree() {
        return Result.success(academicService.getCollegeTree(true));
    }

    @Operation(summary = "获取指导教师列表（管理端）")
    @GetMapping("/guidance-teachers")
    public Result<List<GuidanceTeacherVO>> getGuidanceTeachers() {
        return Result.success(academicService.getGuidanceTeachers(true));
    }

    @Operation(summary = "新增指导教师")
    @PostMapping("/guidance-teachers")
    public Result<Void> createGuidanceTeacher(@Valid @RequestBody GuidanceTeacherDTO dto) {
        academicService.createGuidanceTeacher(dto);
        return Result.success();
    }

    @Operation(summary = "更新指导教师")
    @PutMapping("/guidance-teachers/{id}")
    public Result<Void> updateGuidanceTeacher(@PathVariable Long id, @Valid @RequestBody GuidanceTeacherDTO dto) {
        academicService.updateGuidanceTeacher(id, dto);
        return Result.success();
    }

    @Operation(summary = "删除指导教师")
    @DeleteMapping("/guidance-teachers/{id}")
    public Result<Void> deleteGuidanceTeacher(@PathVariable Long id) {
        academicService.deleteGuidanceTeacher(id);
        return Result.success();
    }

    @Operation(summary = "新增学院")
    @PostMapping("/colleges")
    public Result<Void> createCollege(@Valid @RequestBody CollegeDTO dto) {
        academicService.createCollege(dto);
        return Result.success();
    }

    @Operation(summary = "更新学院")
    @PutMapping("/colleges/{id}")
    public Result<Void> updateCollege(@PathVariable Long id, @Valid @RequestBody CollegeDTO dto) {
        academicService.updateCollege(id, dto);
        return Result.success();
    }

    @Operation(summary = "删除学院")
    @DeleteMapping("/colleges/{id}")
    public Result<Void> deleteCollege(@PathVariable Long id) {
        academicService.deleteCollege(id);
        return Result.success();
    }

    @Operation(summary = "新增专业")
    @PostMapping("/majors")
    public Result<Void> createMajor(@Valid @RequestBody MajorDTO dto) {
        academicService.createMajor(dto);
        return Result.success();
    }

    @Operation(summary = "更新专业")
    @PutMapping("/majors/{id}")
    public Result<Void> updateMajor(@PathVariable Long id, @Valid @RequestBody MajorDTO dto) {
        academicService.updateMajor(id, dto);
        return Result.success();
    }

    @Operation(summary = "删除专业")
    @DeleteMapping("/majors/{id}")
    public Result<Void> deleteMajor(@PathVariable Long id) {
        academicService.deleteMajor(id);
        return Result.success();
    }
}
