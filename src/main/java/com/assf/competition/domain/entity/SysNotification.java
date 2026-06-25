package com.assf.competition.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_notification")
public class SysNotification {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String title;
    private String content;
    private String bizType;
    private Long bizId;
    private Integer readFlag; // 0=未读, 1=已读
    private LocalDateTime createdAt;
    private LocalDateTime readAt;
}
