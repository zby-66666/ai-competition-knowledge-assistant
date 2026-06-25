package com.assf.competition.controller;

import com.assf.competition.common.PageResult;
import com.assf.competition.common.Result;
import com.assf.competition.domain.dto.CompetitionYearDTO;
import com.assf.competition.domain.vo.CompetitionYearVO;
import com.assf.competition.service.CompetitionYearService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "管理端-年度竞赛发布管理")
@RestController
@RequestMapping("/api/admin/competition-years")
@RequiredArgsConstructor
public class AdminCompetitionYearController {
    
    private final CompetitionYearService competitionYearService;
    
    @Operation(summary = "分页查询年度竞赛列表")
    @GetMapping
    public Result<PageResult<CompetitionYearVO>> getCompetitionYearPage(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") int current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "竞赛ID") @RequestParam(required = false) Long competitionId,
            @Parameter(description = "年度") @RequestParam(required = false) Integer year) {
        return Result.success(competitionYearService.getCompetitionYearPage(current, size, competitionId, year));
    }
    
    @Operation(summary = "获取年度竞赛详情")
    @GetMapping("/{id}")
    public Result<CompetitionYearVO> getCompetitionYear(@PathVariable Long id) {
        return Result.success(competitionYearService.getCompetitionYearById(id));
    }
    
    @Operation(summary = "新增年度竞赛发布")
    @PostMapping
    public Result<Void> createCompetitionYear(@Valid @RequestBody CompetitionYearDTO dto) {
        competitionYearService.createCompetitionYear(dto);
        return Result.success();
    }
    
    @Operation(summary = "更新年度竞赛发布")
    @PutMapping("/{id}")
    public Result<Void> updateCompetitionYear(@PathVariable Long id, @Valid @RequestBody CompetitionYearDTO dto) {
        competitionYearService.updateCompetitionYear(id, dto);
        return Result.success();
    }
    
    @Operation(summary = "删除年度竞赛发布")
    @DeleteMapping("/{id}")
    public Result<Void> deleteCompetitionYear(@PathVariable Long id) {
        competitionYearService.deleteCompetitionYear(id);
        return Result.success();
    }
}
