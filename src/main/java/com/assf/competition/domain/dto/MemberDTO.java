package com.assf.competition.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "团队成员DTO")
public class MemberDTO {
    
    @Schema(description = "成员ID")
    private Long id;
    
    @Schema(description = "学生用户ID（通过学号查询后绑定）")
    private Long studentUserId;
    
    @Schema(description = "学号")
    private String studentNo;
    
    @Schema(description = "姓名")
    private String name;
    
    @Schema(description = "学院")
    private String college;
    
    @Schema(description = "专业")
    private String major;
    
    @Schema(description = "是否为负责人")
    private Boolean isLeader;
}
