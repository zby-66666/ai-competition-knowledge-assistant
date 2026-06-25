package com.assf.competition.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_audit_log")
public class SysAuditLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long actorId;
    private String actorRole;
    private String action;
    private String module;
    private String targetType;
    private Long targetId;
    private String detail;
    private String ip;
    private String ua;
    private LocalDateTime createdAt;
}
