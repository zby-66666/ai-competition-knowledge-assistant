package com.assf.competition.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "年度竞赛VO")
public class CompetitionYearVO {
    
    @Schema(description = "ID")
    private Long id;
    
    @Schema(description = "竞赛ID")
    private Long competitionId;
    
    @Schema(description = "竞赛名称")
    private String competitionName;
    
    @Schema(description = "年度")
    private Integer year;
    
    @Schema(description = "参赛形式：1个人/2团队")
    private Integer formType;
    
    @Schema(description = "参赛形式描述")
    private String formTypeDesc;
    
    @Schema(description = "是否开放申报")
    private Boolean isOpen;
    
    @Schema(description = "申报开始时间")
    private LocalDateTime applyStartAt;
    
    @Schema(description = "申报结束时间")
    private LocalDateTime applyEndAt;
    
    @Schema(description = "审核教师用户ID")
    private Long reviewTeacherUserId;
    
    @Schema(description = "审核教师姓名")
    private String reviewTeacherName;
    
    @Schema(description = "备注")
    private String remark;
    
    @Schema(description = "竞赛描述")
    private String competitionDescription;
    
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}
