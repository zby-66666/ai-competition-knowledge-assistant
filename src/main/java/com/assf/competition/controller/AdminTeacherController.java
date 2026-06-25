package com.assf.competition.controller;

import com.assf.competition.common.PageResult;
import com.assf.competition.common.Result;
import com.assf.competition.domain.dto.TeacherDTO;
import com.assf.competition.domain.vo.TeacherProfileVO;
import com.assf.competition.service.TeacherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "管理端-教师管理")
@RestController
@RequestMapping("/api/admin/teachers")
@RequiredArgsConstructor
public class AdminTeacherController {
    
    private final TeacherService teacherService;
    
    @Operation(summary = "分页查询教师列表")
    @GetMapping
    public Result<PageResult<TeacherProfileVO>> getTeacherPage(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") int current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "学院") @RequestParam(required = false) String college,
            @Parameter(description = "工号") @RequestParam(required = false) String teacherNo,
            @Parameter(description = "姓名") @RequestParam(required = false) String name) {
        return Result.success(teacherService.getTeacherPage(current, size, college, teacherNo, name));
    }
    
    @Operation(summary = "获取教师详情")
    @GetMapping("/{userId}")
    public Result<TeacherProfileVO> getTeacher(@PathVariable Long userId) {
        return Result.success(teacherService.getTeacherByUserId(userId));
    }
    
    @Operation(summary = "新增教师")
    @PostMapping
    public Result<Void> createTeacher(@Valid @RequestBody TeacherDTO dto) {
        teacherService.createTeacher(dto);
        return Result.success();
    }
    
    @Operation(summary = "更新教师")
    @PutMapping("/{userId}")
    public Result<Void> updateTeacher(@PathVariable Long userId, @Valid @RequestBody TeacherDTO dto) {
        teacherService.updateTeacher(userId, dto);
        return Result.success();
    }
    
    @Operation(summary = "删除教师（禁用账号）")
    @DeleteMapping("/{userId}")
    public Result<Void> deleteTeacher(@PathVariable Long userId) {
        teacherService.deleteTeacher(userId);
        return Result.success();
    }
}
