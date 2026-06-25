package com.assf.competition.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "审核教师下拉选项VO")
public class ReviewerOptionVO {
    
    @Schema(description = "用户ID")
    private Long id;
    
    @Schema(description = "教师姓名")
    private String realName;
}
