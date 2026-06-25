package com.assf.competition.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class StudentRankingVO {

    private Long userId;

    private String studentNo;

    private String studentName;

    private String college;

    private String major;

    private Long awardCount;

    private BigDecimal awardAmount;

    private Long firstPrizeCount;

    private Long secondPrizeCount;

    private Long thirdPrizeCount;
}
