package com.assf.competition.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "用户信息响应")
public class UserInfoVO {
    
    @Schema(description = "用户ID")
    private Long userId;
    
    @Schema(description = "用户名")
    private String username;
    
    @Schema(description = "角色")
    private String role;
    
    @Schema(description = "学生信息（学生角色时返回）")
    private StudentProfileVO studentProfile;
    
    @Schema(description = "教师信息（教师角色时返回）")
    private TeacherProfileVO teacherProfile;
}
