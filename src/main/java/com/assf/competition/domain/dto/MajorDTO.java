package com.assf.competition.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MajorDTO {

    @NotNull(message = "所属学院不能为空")
    private Long collegeId;

    @NotBlank(message = "专业名称不能为空")
    @Size(max = 100, message = "专业名称最长100位")
    private String majorName;

    @NotNull(message = "排序不能为空")
    private Integer sort;

    private Boolean enabled = true;
}
