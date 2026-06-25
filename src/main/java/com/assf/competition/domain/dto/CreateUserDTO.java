package com.assf.competition.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateUserDTO {
    @NotBlank(message = "用户名不能为空")
    private String username;
    
    @NotBlank(message = "角色不能为空")
    private String role; // ADMIN / REVIEWER
    
    private String password; // 可选，默认123456
    
    private Boolean enabled = true;
    
    // ===== 教师档案信息（REVIEWER角色时使用）=====
    private String teacherNo;    // 工号
    private String name;         // 姓名
    private String college;      // 学院
    private String title;        // 职称
    private String major;        // 专业
}
