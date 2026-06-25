package com.assf.competition.domain.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class CollegeVO {

    private Long id;

    private String collegeName;

    private Integer sort;

    private Boolean enabled;

    private List<MajorVO> majors = new ArrayList<>();
}
