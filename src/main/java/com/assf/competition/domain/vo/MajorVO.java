package com.assf.competition.domain.vo;

import lombok.Data;

@Data
public class MajorVO {

    private Long id;

    private Long collegeId;

    private String majorName;

    private Integer sort;

    private Boolean enabled;
}
