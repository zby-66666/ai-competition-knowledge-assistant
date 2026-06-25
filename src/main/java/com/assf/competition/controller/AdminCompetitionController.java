package com.assf.competition.controller;

import com.assf.competition.common.PageResult;
import com.assf.competition.common.Result;
import com.assf.competition.domain.dto.CompetitionDTO;
import com.assf.competition.domain.vo.CompetitionVO;
import com.assf.competition.service.CompetitionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "管理端-竞赛库管理")
@RestController
@RequestMapping("/api/admin/competitions")
@RequiredArgsConstructor
public class AdminCompetitionController {
    
    private final CompetitionService competitionService;
    
    @Operation(summary = "分页查询竞赛列表")
    @GetMapping
    public Result<PageResult<CompetitionVO>> getCompetitionPage(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") int current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "竞赛名称") @RequestParam(required = false) String name) {
        return Result.success(competitionService.getCompetitionPage(current, size, name));
    }
    
    @Operation(summary = "获取所有竞赛（下拉选择用）")
    @GetMapping("/all")
    public Result<List<CompetitionVO>> getAllCompetitions() {
        return Result.success(competitionService.getAllCompetitions());
    }
    
    @Operation(summary = "获取竞赛详情")
    @GetMapping("/{id}")
    public Result<CompetitionVO> getCompetition(@PathVariable Long id) {
        return Result.success(competitionService.getCompetitionById(id));
    }
    
    @Operation(summary = "新增竞赛")
    @PostMapping
    public Result<Void> createCompetition(@Valid @RequestBody CompetitionDTO dto) {
        competitionService.createCompetition(dto);
        return Result.success();
    }
    
    @Operation(summary = "更新竞赛")
    @PutMapping("/{id}")
    public Result<Void> updateCompetition(@PathVariable Long id, @Valid @RequestBody CompetitionDTO dto) {
        competitionService.updateCompetition(id, dto);
        return Result.success();
    }
    
    @Operation(summary = "删除竞赛")
    @DeleteMapping("/{id}")
    public Result<Void> deleteCompetition(@PathVariable Long id) {
        competitionService.deleteCompetition(id);
        return Result.success();
    }
}
