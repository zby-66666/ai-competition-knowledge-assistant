package com.assf.competition.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_major")
public class SysMajor {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long collegeId;

    private String majorName;

    private Integer sort;

    private Boolean enabled;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
