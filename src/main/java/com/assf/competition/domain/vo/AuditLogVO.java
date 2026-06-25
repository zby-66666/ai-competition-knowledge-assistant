package com.assf.competition.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "审计日志VO")
public class AuditLogVO {
    
    @Schema(description = "ID")
    private Long id;
    
    @Schema(description = "操作者ID")
    private Long actorId;
    
    @Schema(description = "操作者姓名")
    private String actorName;
    
    @Schema(description = "操作者角色")
    private String actorRole;
    
    @Schema(description = "动作")
    private String action;
    
    @Schema(description = "模块")
    private String module;
    
    @Schema(description = "目标类型")
    private String targetType;
    
    @Schema(description = "目标ID")
    private Long targetId;
    
    @Schema(description = "目标名称")
    private String targetName;
    
    @Schema(description = "详情JSON")
    private String detail;
    
    @Schema(description = "IP地址")
    private String ip;
    
    @Schema(description = "User-Agent")
    private String ua;
    
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}
