package com.assf.competition.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "教师个人信息DTO")
public class TeacherProfileDTO {

    @NotBlank(message = "工号不能为空")
    @Schema(description = "工号")
    private String teacherNo;

    @NotBlank(message = "姓名不能为空")
    @Schema(description = "姓名")
    private String name;

    @NotBlank(message = "学院不能为空")
    @Schema(description = "学院")
    private String college;

    @Schema(description = "职称")
    private String title;

    @NotBlank(message = "专业不能为空")
    @Schema(description = "专业")
    private String major;
}
