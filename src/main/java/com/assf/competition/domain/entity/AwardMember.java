package com.assf.competition.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("award_member")
public class AwardMember {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long submissionId;
    
    private Long studentUserId;
    
    private String studentNo;
    
    private String name;
    
    private String college;
    
    private String major;
    
    private Boolean isLeader;
    
    private LocalDateTime createdAt;
}
