package com.assf.competition.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "获奖查询条件DTO")
public class AwardQueryDTO {
    
    @Schema(description = "年度")
    private Integer year;
    
    @Schema(description = "学院")
    private String college;
    
    @Schema(description = "竞赛ID")
    private Long competitionId;
    
    @Schema(description = "获奖类别")
    private String awardCategory;
    
    @Schema(description = "获奖等级")
    private String awardLevel;
    
    @Schema(description = "状态")
    private Integer status;
    
    @Schema(description = "当前页", example = "1")
    private Integer current = 1;
    
    @Schema(description = "每页大小", example = "10")
    private Integer size = 10;
}
