package com.assf.competition.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("teacher_profile")
public class TeacherProfile {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private String teacherNo;
    
    private String name;
    
    private String college;
    
    private String title;
    
    private String major;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}
