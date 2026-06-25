package com.assf.competition.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "申报信息VO")
public class SubmissionVO {
    
    @Schema(description = "申报ID")
    private Long id;
    
    @Schema(description = "年度竞赛ID")
    private Long competitionYearId;

    @Schema(description = "来源类型：CATALOG/EXTERNAL")
    private String sourceType;

    @Schema(description = "系统外竞赛审核状态：0无需/1待审核/2已通过/3已驳回")
    private Integer externalAuditStatus;

    @Schema(description = "系统外竞赛审核意见")
    private String externalAuditComment;

    @Schema(description = "竞赛名称")
    private String competitionName;
    
    @Schema(description = "年度")
    private Integer year;

    @Schema(description = "系统外竞赛简介")
    private String externalCompetitionDescription;
    
    @Schema(description = "参赛形式：1个人/2团队")
    private Integer formType;
    
    @Schema(description = "负责人用户ID")
    private Long leaderStudentUserId;
    
    @Schema(description = "负责人姓名")
    private String leaderStudentName;
    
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
    
    @Schema(description = "证书文件信息")
    private FileVO certificateFile;
    
    @Schema(description = "申报备注")
    private String submissionNote;
    
    @Schema(description = "证书编号")
    private String certificateNo;
    
    @Schema(description = "状态：0草稿/1已提交/2已通过/3已驳回")
    private Integer status;
    
    @Schema(description = "状态描述")
    private String statusDesc;
    
    @Schema(description = "审核人用户ID")
    private Long reviewerUserId;
    
    @Schema(description = "审核人姓名")
    private String reviewerName;
    
    @Schema(description = "审核意见")
    private String reviewComment;
    
    @Schema(description = "审核时间")
    private LocalDateTime reviewedAt;
    
    @Schema(description = "提交时间")
    private LocalDateTime submittedAt;
    
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
    
    @Schema(description = "团队成员列表")
    private List<MemberVO> members;
}
