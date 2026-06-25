package com.assf.competition.domain.vo;

import lombok.Data;

@Data
public class LevelTrendVO {

    private String year;

    private Long totalCount;

    private Long firstPrizeCount;

    private Long secondPrizeCount;

    private Long thirdPrizeCount;
}
