package com.assf.competition.controller;

import com.assf.competition.common.Result;
import com.assf.competition.domain.dto.DictItemDTO;
import com.assf.competition.domain.dto.DictTypeDTO;
import com.assf.competition.domain.entity.SysDictItem;
import com.assf.competition.domain.entity.SysDictType;
import com.assf.competition.service.DictService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Tag(name = "管理端-字典管理")
@RestController
@RequestMapping("/api/admin/dict")
@RequiredArgsConstructor
public class AdminDictController {

    private final DictService dictService;

    // ========== 字典类型 ==========

    @Operation(summary = "字典类型分页列表")
    @GetMapping("/types")
    public Result<Map<String, Object>> getTypes(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        Page<SysDictType> p = dictService.getTypePage(page, size, keyword);
        return Result.success(toPageResult(p));
    }

    @Operation(summary = "新增字典类型")
    @PostMapping("/types")
    public Result<Void> createType(@Valid @RequestBody DictTypeDTO dto) {
        dictService.createType(dto);
        return Result.success();
    }

    @Operation(summary = "修改字典类型")
    @PutMapping("/types/{id}")
    public Result<Void> updateType(@PathVariable Long id, @Valid @RequestBody DictTypeDTO dto) {
        dictService.updateType(id, dto);
        return Result.success();
    }

    @Operation(summary = "启用/禁用字典类型")
    @PutMapping("/types/{id}/enable")
    public Result<Void> enableType(@PathVariable Long id, @RequestParam int enabled) {
        dictService.enableType(id, enabled == 1);
        return Result.success();
    }

    @Operation(summary = "删除字典类型")
    @DeleteMapping("/types/{id}")
    public Result<Void> deleteType(@PathVariable Long id) {
        dictService.deleteType(id);
        return Result.success();
    }

    // ========== 字典项 ==========

    @Operation(summary = "字典项分页列表")
    @GetMapping("/items")
    public Result<Map<String, Object>> getItems(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String typeCode) {
        Page<SysDictItem> p = dictService.getItemPage(page, size, typeCode);
        return Result.success(toPageResult(p));
    }

    @Operation(summary = "新增字典项")
    @PostMapping("/items")
    public Result<Void> createItem(@Valid @RequestBody DictItemDTO dto) {
        dictService.createItem(dto);
        return Result.success();
    }

    @Operation(summary = "修改字典项")
    @PutMapping("/items/{id}")
    public Result<Void> updateItem(@PathVariable Long id, @Valid @RequestBody DictItemDTO dto) {
        dictService.updateItem(id, dto);
        return Result.success();
    }

    @Operation(summary = "启用/禁用字典项")
    @PutMapping("/items/{id}/enable")
    public Result<Void> enableItem(@PathVariable Long id, @RequestParam int enabled) {
        dictService.enableItem(id, enabled == 1);
        return Result.success();
    }

    @Operation(summary = "删除字典项")
    @DeleteMapping("/items/{id}")
    public Result<Void> deleteItem(@PathVariable Long id) {
        dictService.deleteItem(id);
        return Result.success();
    }

    private <T> Map<String, Object> toPageResult(Page<T> page) {
        Map<String, Object> result = new HashMap<>();
        result.put("records", page.getRecords());
        result.put("total", page.getTotal());
        return result;
    }
}
