package com.assf.competition.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "审核教师-年度竞赛VO（带统计）")
public class ReviewerCompetitionYearVO {
    
    @Schema(description = "竞赛年度ID")
    private Long id;
    
    @Schema(description = "竞赛ID")
    private Long competitionId;
    
    @Schema(description = "竞赛名称")
    private String competitionName;
    
    @Schema(description = "竞赛描述")
    private String competitionDescription;
    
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
    
    @Schema(description = "待审核数量")
    private Integer pendingCount;
    
    @Schema(description = "已通过数量")
    private Integer approvedCount;
    
    @Schema(description = "已驳回数量")
    private Integer rejectedCount;
    
    @Schema(description = "总申报数量")
    private Integer totalCount;
}
