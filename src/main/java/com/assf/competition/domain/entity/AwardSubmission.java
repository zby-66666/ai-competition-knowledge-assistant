package com.assf.competition.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("award_submission")
public class AwardSubmission {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long competitionYearId;

    private String sourceType;

    private String externalCompetitionName;

    private String externalCompetitionDescription;

    private Integer externalCompetitionYear;

    private Integer externalFormType;

    private Integer externalAuditStatus;

    private String externalAuditComment;

    private Long externalAuditorUserId;

    private LocalDateTime externalAuditedAt;
    
    private Long leaderStudentUserId;
    
    private String workName;
    
    private LocalDate awardTime;
    
    private String awardCategory;
    
    private String awardLevel;
    
    private BigDecimal awardAmount;
    
    private String guidanceTeacherName;
    
    private String guidanceTeacherCollege;
    
    private Long certificateFileId;
    
    private String submissionNote;
    
    /**
     * 证书编号（同一年度竞赛下唯一）
     */
    private String certificateNo;
    
    private Integer status;
    
    private Long reviewerUserId;
    
    private String reviewComment;
    
    private LocalDateTime reviewedAt;
    
    private LocalDateTime submittedAt;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}
