package com.assf.competition.controller;

import com.assf.competition.common.Result;
import com.assf.competition.domain.vo.DictItemVO;
import com.assf.competition.service.DictService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "公共-字典接口")
@RestController
@RequestMapping("/api/dict")
@RequiredArgsConstructor
public class DictController {

    private final DictService dictService;

    @Operation(summary = "获取字典项列表（公共）")
    @GetMapping("/{typeCode}")
    public Result<List<DictItemVO>> getItems(@PathVariable String typeCode) {
        return Result.success(dictService.getItemsByTypeCode(typeCode));
    }
}
