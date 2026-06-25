package com.assf.competition.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 竞赛年度下拉选项VO
 */
@Data
@Schema(description = "竞赛年度下拉选项")
public class CompetitionYearOptionVO {
    
    @Schema(description = "竞赛年度ID")
    private Long competitionYearId;
    
    @Schema(description = "年度")
    private Integer year;
    
    @Schema(description = "竞赛名称")
    private String competitionName;
    
    @Schema(description = "申报开始时间")
    private LocalDateTime applyStartAt;
    
    @Schema(description = "申报结束时间")
    private LocalDateTime applyEndAt;
}
