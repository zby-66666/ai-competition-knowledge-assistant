package com.assf.competition.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class StudentAwardDetailVO {

    private Long submissionId;

    private Long studentUserId;

    private String studentNo;

    private String studentName;

    private String college;

    private String major;

    private String competitionName;

    private Integer year;

    private String workName;

    private LocalDate awardTime;

    private String awardCategory;

    private String awardLevel;

    private BigDecimal awardAmount;

    private String statusDesc;

    private LocalDateTime submittedAt;
}
