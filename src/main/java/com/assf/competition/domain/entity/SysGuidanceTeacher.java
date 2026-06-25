package com.assf.competition.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_guidance_teacher")
public class SysGuidanceTeacher {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String teacherName;

    private String college;

    private Integer sort;

    private Boolean enabled;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
