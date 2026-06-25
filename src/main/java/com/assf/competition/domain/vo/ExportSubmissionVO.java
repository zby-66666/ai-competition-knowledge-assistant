package com.assf.competition.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 导出查询结果VO（用于组装导出数据）
 */
@Data
public class ExportSubmissionVO {

    private Long id;
    private Long competitionYearId;
    private String competitionName;
    private Long leaderStudentUserId;
    private String workName;
    private LocalDate awardTime;
    private String awardCategory;
    private String awardLevel;
    private BigDecimal awardAmount;
    private String guidanceTeacherName;
    private String guidanceTeacherCollege;
    private Long certificateFileId;
    private String certificateFileName;
    private Integer status;

    // 队长信息（回退用）
    private String leaderStudentNo;
    private String leaderName;
    private String leaderCollege;
    private String leaderMajor;
}
