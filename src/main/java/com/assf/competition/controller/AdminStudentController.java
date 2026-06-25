package com.assf.competition.controller;

import com.assf.competition.common.PageResult;
import com.assf.competition.common.Result;
import com.assf.competition.domain.dto.StudentDTO;
import com.assf.competition.domain.vo.StudentProfileVO;
import com.assf.competition.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "管理端-学生管理")
@RestController
@RequestMapping("/api/admin/students")
@RequiredArgsConstructor
public class AdminStudentController {
    
    private final StudentService studentService;
    
    @Operation(summary = "分页查询学生列表")
    @GetMapping
    public Result<PageResult<StudentProfileVO>> getStudentPage(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") int current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "学院") @RequestParam(required = false) String college,
            @Parameter(description = "学号") @RequestParam(required = false) String studentNo,
            @Parameter(description = "姓名") @RequestParam(required = false) String name) {
        return Result.success(studentService.getStudentPage(current, size, college, studentNo, name));
    }
    
    @Operation(summary = "获取学生详情")
    @GetMapping("/{userId}")
    public Result<StudentProfileVO> getStudent(@PathVariable Long userId) {
        return Result.success(studentService.getStudentByUserId(userId));
    }
    
    @Operation(summary = "新增学生")
    @PostMapping
    public Result<Void> createStudent(@Valid @RequestBody StudentDTO dto) {
        studentService.createStudent(dto);
        return Result.success();
    }
    
    @Operation(summary = "更新学生")
    @PutMapping("/{userId}")
    public Result<Void> updateStudent(@PathVariable Long userId, @Valid @RequestBody StudentDTO dto) {
        studentService.updateStudent(userId, dto);
        return Result.success();
    }
    
    @Operation(summary = "删除学生（禁用账号）")
    @DeleteMapping("/{userId}")
    public Result<Void> deleteStudent(@PathVariable Long userId) {
        studentService.deleteStudent(userId);
        return Result.success();
    }
}
