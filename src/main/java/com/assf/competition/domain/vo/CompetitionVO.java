package com.assf.competition.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "竞赛信息VO")
public class CompetitionVO {
    
    @Schema(description = "竞赛ID")
    private Long id;
    
    @Schema(description = "竞赛名称")
    private String name;
    
    @Schema(description = "竞赛描述")
    private String description;
    
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
    
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
