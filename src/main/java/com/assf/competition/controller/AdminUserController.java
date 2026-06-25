package com.assf.competition.controller;

import com.assf.competition.common.Result;
import com.assf.competition.domain.dto.CreateUserDTO;
import com.assf.competition.domain.vo.UserVO;
import com.assf.competition.service.UserService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "管理端-用户管理")
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;

    @Operation(summary = "用户分页列表")
    @GetMapping("/users")
    public Result<Map<String, Object>> getUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Boolean enabled,
            @RequestParam(required = false) String keyword) {
        Page<UserVO> p = userService.getUserPage(page, size, role, enabled, keyword);
        Map<String, Object> result = new HashMap<>();
        result.put("records", p.getRecords());
        result.put("total", p.getTotal());
        return Result.success(result);
    }

    @Operation(summary = "获取审核教师列表（用于下拉选择）")
    @GetMapping("/reviewers")
    public Result<List<Map<String, Object>>> getReviewers() {
        return Result.success(userService.getReviewerList());
    }

    @Operation(summary = "创建用户")
    @PostMapping("/users")
    public Result<Void> createUser(@Valid @RequestBody CreateUserDTO dto) {
        userService.createUser(dto);
        return Result.success();
    }

    @Operation(summary = "启用/禁用用户")
    @PutMapping("/users/{id}/enable")
    public Result<Void> enableUser(@PathVariable Long id, @RequestParam int enabled) {
        userService.enableUser(id, enabled == 1);
        return Result.success();
    }

    @Operation(summary = "重置密码")
    @PostMapping("/users/{id}/reset-password")
    public Result<Map<String, String>> resetPassword(@PathVariable Long id) {
        String newPassword = userService.resetPassword(id);
        Map<String, String> result = new HashMap<>();
        result.put("newPassword", newPassword);
        return Result.success(result);
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/users/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }
}
