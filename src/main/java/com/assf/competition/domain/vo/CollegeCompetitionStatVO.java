package com.assf.competition.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CollegeCompetitionStatVO {

    private String competitionName;

    private Long awardCount;

    private BigDecimal awardAmount;
}
