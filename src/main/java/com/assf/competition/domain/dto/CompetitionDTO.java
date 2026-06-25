package com.assf.competition.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "竞赛信息DTO")
public class CompetitionDTO {
    
    @Schema(description = "竞赛ID")
    private Long id;
    
    @NotBlank(message = "竞赛名称不能为空")
    @Schema(description = "竞赛名称")
    private String name;
    
    @Schema(description = "竞赛描述")
    private String description;
}
