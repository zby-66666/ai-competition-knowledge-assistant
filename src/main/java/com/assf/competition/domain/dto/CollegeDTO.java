package com.assf.competition.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CollegeDTO {

    @NotBlank(message = "学院名称不能为空")
    @Size(max = 100, message = "学院名称最长100位")
    private String collegeName;

    @NotNull(message = "排序不能为空")
    private Integer sort;

    private Boolean enabled = true;
}
