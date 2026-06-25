package com.assf.competition.domain.vo;

import lombok.Data;

@Data
public class GuidanceTeacherVO {

    private Long id;

    private String teacherName;

    private String college;

    private Integer sort;

    private Boolean enabled;
}
