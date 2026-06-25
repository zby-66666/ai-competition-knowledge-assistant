package com.assf.competition.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class GuidanceTeacherDTO {

    @NotBlank(message = "指导教师姓名不能为空")
    @Size(max = 50, message = "指导教师姓名最长50位")
    private String teacherName;

    @NotBlank(message = "所属学院不能为空")
    @Size(max = 100, message = "所属学院最长100位")
    private String college;

    @NotNull(message = "排序不能为空")
    private Integer sort;

    private Boolean enabled = true;
}
