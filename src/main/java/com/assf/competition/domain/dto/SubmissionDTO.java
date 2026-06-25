package com.assf.competition.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "申报信息DTO")
public class SubmissionDTO {
    
    @Schema(description = "申报ID")
    private Long id;
    
    @Schema(description = "年度竞赛ID")
    private Long competitionYearId;

    @Schema(description = "来源类型：CATALOG/EXTERNAL")
    private String sourceType;

    @Schema(description = "系统外竞赛名称")
    private String externalCompetitionName;

    @Schema(description = "系统外竞赛简介")
    private String externalCompetitionDescription;

    @Schema(description = "系统外竞赛年度")
    private Integer externalCompetitionYear;

    @Schema(description = "系统外竞赛形式：1个人/2团队")
    private Integer externalFormType;
    
    @NotBlank(message = "作品名称不能为空")
    @Schema(description = "作品名称")
    private String workName;
    
    @Schema(description = "获奖时间")
    private LocalDate awardTime;
    
    @Schema(description = "获奖类别")
    private String awardCategory;
    
    @Schema(description = "获奖等级")
    private String awardLevel;
    
    @Schema(description = "奖金金额")
    private BigDecimal awardAmount;
    
    @Schema(description = "指导教师姓名")
    private String guidanceTeacherName;
    
    @Schema(description = "指导教师学院")
    private String guidanceTeacherCollege;
    
    @Schema(description = "证书文件ID")
    private Long certificateFileId;
    
    @Schema(description = "申报备注")
    private String submissionNote;
    
    @Schema(description = "证书编号")
    private String certificateNo;
    
    @Schema(description = "团队成员列表")
    private List<MemberDTO> members;
}
