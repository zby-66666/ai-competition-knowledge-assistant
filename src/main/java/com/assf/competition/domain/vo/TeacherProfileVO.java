package com.assf.competition.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "教师信息VO")
public class TeacherProfileVO {
    
    @Schema(description = "ID")
    private Long id;
    
    @Schema(description = "用户ID")
    private Long userId;
    
    @Schema(description = "用户名")
    private String username;
    
    @Schema(description = "工号")
    private String teacherNo;
    
    @Schema(description = "姓名")
    private String name;
    
    @Schema(description = "学院")
    private String college;
    
    @Schema(description = "职称")
    private String title;
    
    @Schema(description = "专业")
    private String major;
    
    @Schema(description = "账号状态")
    private Boolean enabled;
    
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}
